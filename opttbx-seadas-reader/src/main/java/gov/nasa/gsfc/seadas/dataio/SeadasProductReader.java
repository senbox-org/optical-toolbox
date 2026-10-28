/*
 * Copyright (C) 2014 Brockmann Consult GmbH (info@brockmann-consult.de)
 *
 * This program is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the Free
 * Software Foundation; either version 3 of the License, or (at your option)
 * any later version.
 * This program is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program; if not, see http://www.gnu.org/licenses/
 */
package gov.nasa.gsfc.seadas.dataio;

import com.bc.ceres.core.ProgressMonitor;
import eu.esa.snap.core.dataio.cache.*;
import org.esa.snap.core.dataio.AbstractProductReader;
import org.esa.snap.core.dataio.ProductIOException;
import org.esa.snap.core.dataio.ProductReaderPlugIn;
import org.esa.snap.core.datamodel.Band;
import org.esa.snap.core.datamodel.Product;
import org.esa.snap.core.datamodel.ProductData;
import org.esa.snap.core.util.SystemUtils;
import org.esa.snap.dataio.netcdf.remote.RemoteFileAccess;
import org.esa.snap.dataio.netcdf.util.NetcdfFileOpener;
import ucar.nc2.Attribute;
import ucar.nc2.Group;
import ucar.nc2.NetcdfFile;
import ucar.nc2.Variable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;


public class SeadasProductReader extends AbstractProductReader implements CacheDataProvider {

    private NetcdfFile ncfile;
    private ProductType productType;
    private SeadasFileReader seadasFileReader;
    private ProductCache productCache;
    /** Per band, the download of its chunks from a remote file; started by the band's first read. */
    private final Map<String, CompletableFuture<Void>> bandPrefetches = new ConcurrentHashMap<>();

    enum Mission {
        OCI("OCI");

        private final String name;

        Mission(String nm) {
            name = nm;
        }

        public String toString() {
            return name;
        }
    }

    enum ProcessingLevel {
        L1A("L1A"),
        L1B("L1B"),
        L1C("L1C"),
        L2("L2"),
        L3b("L3 Binned"),
        L3m("L3 Mapped");

        private final String name;

        ProcessingLevel(String nm) {
            name = nm;
        }

        public String toString() {
            return name;
        }
    }


    enum ProductType {
        ANCNRT("SeaWiFS Near Real-Time Ancillary Data"),
        ANCNRT2("NCEP Reanalysis 2 Ancillary Data"),
        ANCCLIM("SeaWiFS Climatological Ancillary Data"),
        Bathy("Bathymetry"),
        BrowseFile("Browse Product"),
        Level1A_Aquarius("Aquarius Level 1A"),
        Level2_Aquarius("Aquarius Level 2"),
        Level1A_CZCS("CZCS Level 1A"),
        Level2_CZCS("Level 2"),
        Level1A_Hawkeye("Hawkeye Level 1A"),
        Level1A_OCTS("OCTS Level 1A"),
        Level1A_Seawifs("SeaWiFS Level 1A"),
        Level1B("Generic Level 1B"),
        Level1B_HICO("HICO L1B"),
        Level1B_PACE("PACE L1B"),
        Level1B_Modis("MODIS Level 1B"),
        Level1B_OCM2("OCM2_L1B"),
        Level1B_PaceOCI("PaceOCI_L1B"),
        Level1C_Pace("Pace_L1C"),
        Level2("Level 2"),
        Level2_DscovrEpic("DscovrEpic Level 2"),
        Level2_Pace("Pace Level-2"),
        Level2_PaceOCIS("OCIS Level-2"),
        Level3_Bin("Level 3 Binned"),
        Level3_NSIDC_CDR("Level 3 NSIDC CDR"),
        MEaSUREs("MEaSUREs Mapped"),
        MEaSUREs_Bin("MEaSUREs Binned"),
        OISST("Daily-OI"),
        SeadasMapped("SeaDAS Mapped"),
        SMI("Level 3 Mapped"),
        Level3_SeadasMapped("Level 3 Mapped"),
        VIIRS_IP("VIIRS IP"),
        VIIRS_SDR("VIIRS SDR"),
        VIIRS_EDR("VIIRS EDR"),
        VIIRS_GEO("VIIRS GEO"),
        VIIRS_L1B("VIIRS L1B"),
        UNKNOWN("WHATUTALKINBOUTWILLIS");


        private final String name;

        ProductType(String nm) {
            name = nm;
        }

        public String toString() {
            return name;
        }
    }


    /**
     * Constructs a new abstract product reader.
     *
     * @param readerPlugIn the reader plug-in which created this reader, can be {@code null} for internal reader
     *                     implementations
     */
    protected SeadasProductReader(ProductReaderPlugIn readerPlugIn) {
        super(readerPlugIn);

        productCache = null;
        ncfile = null;
    }

    @Override
    protected Product readProductNodesImpl() throws IOException {
        productCache = new ProductCache(this);
        CacheManager.getInstance().register(productCache);

        try {
//            Product product;
            ncfile = NetcdfFileOpener.open(SeadasHelper.getNetcdfInput(getInput()));
            if (ncfile == null) {
                throw new IOException("Not a NetCDF/HDF file: " + getInput());
            }
            if (isRemoteInput()) {
                prefetchVariablesReadAtOpen();
            }
            productType = findProductType();
            seadasFileReader = getReaderFromProductType(productType, this);
            // @todo 1 tb refactor 2026-04-22
            seadasFileReader.setProductCache(productCache);

            Product product = seadasFileReader.createProduct();

            configurePreferredTileSize(product);
            return product;

        } catch (IOException e) {
            throw new ProductIOException(e.getMessage(), e);
        }
    }

    /**
     * On the first read of a band from a remote file, fetches all chunks holding that band in parallel.
     * The image views ask for a band tile by tile, and each tile would otherwise cost a round trip per chunk.
     */
    /**
     * The first read of a band downloads all of its chunks; concurrent reads of the same band wait for that
     * instead of fetching chunks one by one alongside it. Reads of other bands are not held up.
     */
    private void awaitBandPrefetch(Band band) {
        CompletableFuture<Void> mine = new CompletableFuture<>();
        CompletableFuture<Void> running = bandPrefetches.putIfAbsent(band.getName(), mine);
        if (running == null) {
            try {
                prefetchBand(band);
            } finally {
                mine.complete(null);
            }
        } else {
            running.join();
        }
    }

    private void prefetchBand(Band band) {
        Variable variable = variableOf(band);
        if (variable == null) {
            return;
        }
        try {
            // readBandData holds the file reader's lock while it uses the file handle
            RemoteFileAccess.prefetchVariables(ncfile, List.of(variable), seadasFileReader);
        } catch (IOException e) {
            SystemUtils.LOG.log(Level.FINE, "Prefetch failed for band " + band.getName(), e);
        }
    }

    /**
     * The variable, or the one-wavelength slice of a 3-D variable, that holds a band's data. Mirrors the
     * lookup in {@link SeadasFileReader#readBandData}: the PACE L1B reader maps the file variable's name
     * (rhot_blue), not each band's (rhot_blue_442).
     */
    private Variable variableOf(Band band) {
        Map<String, Variable> variables = seadasFileReader.variableMap;
        if (variables == null) {
            return null;
        }
        Variable variable = variables.get(band.getName());
        int index = band.getSpectralBandIndex();
        if (variable == null && index >= 0) {
            Variable spectral = variables.get(seadasFileReader.getNcVariableName(band.getName()));
            if (spectral != null && spectral.getRank() == 3 && index < spectral.getShape(0)) {
                try {
                    variable = spectral.slice(0, index);
                } catch (ucar.ma2.InvalidRangeException e) {
                    return null;
                }
            }
        }
        return variable;
    }

    /**
     * Groups and variables the file readers read in full while creating the product
     * (geolocation for the geocoding, per-scan and per-band metadata).
     */
    private static final String[] GROUPS_READ_AT_OPEN = {"scan_line_attributes", "sensor_band_parameters"};
    private static final String[] VARIABLES_READ_AT_OPEN = {
            "navigation_data/latitude", "navigation_data/longitude", "navigation_data/tilt",
            "geolocation_data/latitude", "geolocation_data/longitude"};

    /**
     * On a remote file, fetches the chunks of everything read at open in parallel, instead of one
     * network round trip per chunk.
     */
    private void prefetchVariablesReadAtOpen() {
        List<Variable> variables = new ArrayList<>();
        for (String groupName : GROUPS_READ_AT_OPEN) {
            Group group = ncfile.findGroup(groupName);
            if (group != null) {
                variables.addAll(group.getVariables());
            }
        }
        for (String name : VARIABLES_READ_AT_OPEN) {
            Variable variable = ncfile.findVariable(name);
            if (variable != null) {
                variables.add(variable);
            }
        }
        try {
            // Chunk indexes of all variables: creating the product and the first read of each band need them.
            RemoteFileAccess.prefetchChunkIndexes(ncfile, ncfile.getVariables());
            RemoteFileAccess.prefetchVariables(ncfile, variables);
        } catch (IOException e) {
            // not fatal: the readers fetch whatever is still missing
            SystemUtils.LOG.log(Level.FINE, "Prefetch failed for " + getInput(), e);
        }
    }

    // package access for testing only tb 2026-03-18
    static SeadasFileReader getReaderFromProductType(ProductType productType, SeadasProductReader reader) throws IOException {
        switch (productType) {
            case Level1A_Aquarius:
            case Level2_Aquarius:
                return new AquariusL2FileReader(reader);
            case Level2:
            case Level1B:
            case Level2_CZCS:
            case Level2_Pace:
            case Level2_PaceOCIS:
                return new L2FileReader(reader);
            case Level2_DscovrEpic:
                return new L2DscovrEpicFileReader(reader);
            case Level1A_CZCS:
                return new L1ACzcsFileReader(reader);
            case Level1A_Hawkeye:
                return new L1AHawkeyeFileReader(reader);
            case Level1A_OCTS:
                return new L1AOctsFileReader(reader);
            case Level1A_Seawifs:
                return new L1ASeawifsFileReader(reader);
            case Level1B_Modis:
                return new L1BModisFileReader(reader);
            case Level1B_HICO:
                return new L1BHicoFileReader(reader);
            case Level1B_OCM2:
                return new L1BOcm2FileReader(reader);
            case Level1B_PaceOCI:
                return new L1BPaceOciFileReader(reader);
            case Level1C_Pace:
                return new L1CPaceFileReader(reader);
            case Level3_Bin:
                return new L3BinFileReader(reader);
            case MEaSUREs_Bin:
                return new MeasuresL3BinFileReader(reader);
            case Level3_NSIDC_CDR:
                return new NSIDCSeaIceFileReader(reader);
            case BrowseFile:
                return new BrowseProductReader(reader);
            case SMI:
            case ANCNRT:
            case ANCNRT2:
            case ANCCLIM:
            case OISST:
            case Bathy:
            case MEaSUREs:
                return new SMIFileReader(reader);
            case Level3_SeadasMapped:
                return new Level3_SeadasMappedFileReader(reader);
            case SeadasMapped:
                return new SeadasMappedFileReader(reader);
            case VIIRS_IP:
            case VIIRS_SDR:
            case VIIRS_EDR:
            case VIIRS_GEO:
                return new ViirsXDRFileReader(reader);
            case VIIRS_L1B:
                return new L1BViirsFileReader(reader);
            default:
                throw new IOException("Unrecognized product type");
        }
    }

    @Override
    public void close() throws IOException {
        if (productCache != null) {
            CacheManager.getInstance().remove(productCache);
            productCache = null;
        }

        if (ncfile != null) {
            ncfile.close();
            ncfile = null;
        }
    }

    @Override
    protected void readBandRasterDataImpl(int sourceOffsetX, int sourceOffsetY, int sourceWidth, int sourceHeight,
                                          int sourceStepX, int sourceStepY, Band destBand, int destOffsetX,
                                          int destOffsetY, int destWidth, int destHeight, ProductData destBuffer,
                                          ProgressMonitor pm) throws IOException {
        if (isRemoteInput()) {
            awaitBandPrefetch(destBand);
        }
        try {
            seadasFileReader.readBandData(destBand, sourceOffsetX, sourceOffsetY, sourceWidth, sourceHeight,
                    sourceStepX, sourceStepY, destBuffer, pm);
        } catch (Exception e) {
            final ProductIOException exception = new ProductIOException(e.getMessage());
            exception.setStackTrace(e.getStackTrace());
            throw exception;
        }
    }

    /**
     * @return the local input file, or null when the product is read from a remote (http/https) location
     */
    public File getInputFile() {
        return SeadasHelper.getInputFile(getInput());
    }

    /**
     * @return the input's file name, for local files and remote locations alike
     */
    public String getInputName() {
        Object input = getInput();
        if (SeadasHelper.isRemote(input)) {
            return RemoteFileAccess.getFileName(input.toString());
        }
        return getInputFile().getName();
    }

    public boolean isRemoteInput() {
        return SeadasHelper.isRemote(getInput());
    }

    public NetcdfFile getNcfile() {
        return ncfile;
    }

    public ProductType getProductType() {
        return productType;
    }

    static boolean checkEqcProjection(Attribute mapProjectionAttribute) {
        if (mapProjectionAttribute == null) {
            return false;
        }
        try {
            String projection = mapProjectionAttribute.getStringValue();
            return projection.contains("proj=eqc") || projection.contains("Equidistant Cylindrical");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean checkSeadasMapped() {
        try {
            List<Variable> seadasMappedVariables = ncfile.getVariables();
            return seadasMappedVariables.get(0).findAttribute("Projection_Category").isString();
        } catch (Exception e) {
            return false;
        }
    }

    public ProductType checkMEaSUREs() {
        try {
            Attribute indexes = ncfile.findGlobalAttribute("Data_Bins");
            if (indexes != null) {
                return ProductType.MEaSUREs_Bin;
            } else {
                return ProductType.MEaSUREs;
            }

        } catch (Exception ignored) {
        }
        return ProductType.UNKNOWN;
    }

    public boolean checkModisL1B() {
        Group modisl1bGroup = ncfile.findGroup("MODIS_SWATH_Type_L1B");
        return modisl1bGroup != null;
    }

    public ProductType checkViirsXDR() {
        Attribute platformShortName = ncfile.findGlobalAttribute("Platform_Short_Name");
        try {
            if ("NPP".equals(platformShortName.getStringValue())) {
                Group dataProduct = ncfile.findGroup("Data_Products");
                if (dataProduct.getGroups().get(0).getShortName().matches("VIIRS.*IP")) {
                    return ProductType.VIIRS_IP;
                }
                if (dataProduct.getGroups().get(0).getShortName().matches("VIIRS.*SDR")) {
                    return ProductType.VIIRS_SDR;
                }
                if (dataProduct.getGroups().get(0).getShortName().matches("VIIRS.*EDR")) {
                    return ProductType.VIIRS_EDR;
                }
                if (dataProduct.getGroups().get(0).getShortName().matches("VIIRS.*GEO.*")) {
                    return ProductType.VIIRS_GEO;
                }
            }

        } catch (Exception ignored) {
        }
        return ProductType.UNKNOWN;
    }

    private boolean checkDscoverEpicL2() {
        Attribute scene_title = ncfile.findGlobalAttribute("HDFEOS_ADDITIONAL_FILE_ATTRIBUTES_LocalGranuleID");
        return scene_title != null && scene_title.toString().contains("EPIC-DSCOVR_L2");
    }

    private boolean checkHicoL1B() {
        Attribute hicol1bName = ncfile.findGlobalAttribute("metadata_FGDC_Identification_Information_Platform_and_Instrument_Identification_Instrument_Short_Name");
        if (hicol1bName != null && "hico".equals(hicol1bName.getStringValue(0))) {
            Attribute level = ncfile.findGlobalAttribute("metadata_FGDC_Identification_Information_Processing_Level_Processing_Level_Identifier");
            return level != null && "Level-1B".equals(level.getStringValue(0));
        }
        return false;
    }

    private ProductType checkViirsL1B() {
        Attribute instrumentName = ncfile.findGlobalAttribute("instrument");
        Attribute processingLevel = ncfile.findGlobalAttribute("processing_level");

        if (instrumentName != null) {
            if (processingLevel != null) {
                if ("VIIRS".equals(instrumentName.getStringValue()) && "L1B".equals(processingLevel.getStringValue())) {
                    return ProductType.VIIRS_L1B;
                }
            }
        }
        return ProductType.UNKNOWN;
    }

    public ProductType findProductType() throws ProductIOException {
        Attribute titleAttr = ncfile.findGlobalAttributeIgnoreCase("Title");
        Attribute processing_levelAttr = ncfile.findGlobalAttributeIgnoreCase("processing_level");
        Attribute instrumentAttr = ncfile.findGlobalAttributeIgnoreCase("instrument");

        String title;
        String processing_level = null;
        String instrument;
        ProductType tmp;
        if (titleAttr != null) {
            title = titleAttr.getStringValue().trim();
            processing_level = getStringAttributeValue(processing_levelAttr);
            instrument = getStringAttributeValue(instrumentAttr);

            final ProductType detectedType = findProductTypeWithoutFileAccess(title, processing_level, instrument);
            if (detectedType != ProductType.UNKNOWN) {
                return detectedType;
            }

            if (title.contains("GSM") && (tmp = checkMEaSUREs()) != ProductType.UNKNOWN) {
                return tmp;
            } else if (title.contains("VIIRS") && (tmp = checkViirsL1B()) != ProductType.UNKNOWN) {
                return tmp;
            }
        } else if (checkModisL1B()) {
            return ProductType.Level1B_Modis;
        } else if (checkDscoverEpicL2()) {
            return ProductType.Level2_DscovrEpic;
        } else if (checkHicoL1B()) {
            return ProductType.Level1B_HICO;
        } else if ((tmp = checkViirsXDR()) != ProductType.UNKNOWN) {
            return tmp;
        } else if (checkSeadasMapped()) {
            return ProductType.SeadasMapped;
        }

        throw new ProductIOException("Unrecognized product type");

    }

    // package access for testing only tb 2026-03-18
    static ProductType findProductTypeWithoutFileAccess(String title, String processing_level, String instrument) {
        if ("Oceansat OCM2 Level-1B Data".equals(title)) {
            return ProductType.Level1B_OCM2;
        } else if (title.contains("CZCS Level-2 Data")) {
            return ProductType.Level2_CZCS;
        } else if (title.contains("Aquarius Level 1A Data")) {
            return ProductType.Level1A_Aquarius;
        } else if (title.contains("Aquarius Level 2 Data")) {
            return ProductType.Level2_Aquarius;
        } else if (title.contains("PACE OCI Level-1B Data")) {
            return ProductType.Level1B_PaceOCI;
        } else if (title.contains("PACE OCI Level-1C Data")
                || title.contains("PACE SPEXone Level-1C Data")
                || title.contains("HARP2 Level-1C Data")) {
            return ProductType.Level1C_Pace;
        } else if (processing_level != null && instrument != null && processing_level.toUpperCase().contains("1C")) {
            if (instrument.toUpperCase().contains("OCI")
                    || instrument.toUpperCase().contains("HARP")
                    || instrument.toUpperCase().contains("SPEXONE")) {
                return ProductType.Level1C_Pace;
            }
        } else if ("OCIS Level-2 Data".equals(title)) {
            return ProductType.Level2_PaceOCIS;
        } else if (title.contains("OCI Level-2 Data")) {
            return ProductType.Level2_Pace;
        } else if (title.contains("HARP2 Level-2")) {
            return ProductType.Level2_Pace;
        } else if (title.contains("SPEXone Level-2")) {
            return ProductType.Level2_Pace;
        } else if (title.contains("Level-1B")) {
            return ProductType.Level1B;
        } else if ("CZCS Level-1A Data".equals(title)) {
            return ProductType.Level1A_CZCS;
        } else if (title.contains("Hawkeye Level-1A Data")) {
            return ProductType.Level1A_Hawkeye;
        } else if ("OCTS Level-1A GAC Data".equals(title)) {
            return ProductType.Level1A_OCTS;
        } else if (title.contains("Browse")) {
            return ProductType.BrowseFile;
        } else if (title.contains("Level-2")) {
            return ProductType.Level2;
        } else if (title.contains("Level 2")) {
            return ProductType.Level2;
        } else if ("SeaWiFS Level-1A Data".equals(title)) {
            return ProductType.Level1A_Seawifs;
        } else if ("NOAA/NSIDC Climate Data Record of Passive Microwave Sea Ice Concentration Version 4".equals(title)) {
            return ProductType.Level3_NSIDC_CDR;
        } else if (title.contains("Daily-OI")) {
            return ProductType.OISST;
        } else if (title.contains("ETOPO")) {
            return ProductType.Bathy;
        } else if ("SeaWiFS Near Real-Time Ancillary Data".equals(title)) {
            return ProductType.ANCNRT;
        } else if ("NCEP Reanalysis 2 Ancillary Data".equals(title)) {
            return ProductType.ANCNRT2;
        } else if ("SeaWiFS Climatological Ancillary Data".equals(title)) {
            return ProductType.ANCCLIM;
        } else if (title.contains("Level-3") && title.contains("Mapped Image")) {
            return ProductType.Level3_SeadasMapped;
        } else if (title.matches("(.*)Level-3 Standard Mapped Image") || title.matches("(.*)Level-3 Equidistant Cylindrical Mapped Image")) {
            return ProductType.SMI;
        } else if (title.contains("Level-3 Binned Data") || title.contains("level-3_binned_data")) {
            return ProductType.Level3_Bin;
        }
        return ProductType.UNKNOWN;
    }

    private static String getStringAttributeValue(Attribute processing_levelAttr) {
        if (processing_levelAttr != null) {
            final String stringValue = processing_levelAttr.getStringValue();
            if (stringValue != null) {
                return stringValue.trim();
            }
        }
        return null;
    }

    @Override
    public VariableDescriptor getVariableDescriptor(String variableName) throws IOException {
        return seadasFileReader.getVariableDescriptor(variableName);
    }

    @Override
    public DataBuffer readCacheBlock(String variableName, int[] offsets, int[] shapes, ProductData targetData) throws IOException {
        return seadasFileReader.readCacheBlock(variableName, offsets, shapes, targetData);
    }
}
