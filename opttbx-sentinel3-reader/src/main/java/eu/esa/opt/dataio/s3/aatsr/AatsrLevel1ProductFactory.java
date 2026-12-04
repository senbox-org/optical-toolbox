package eu.esa.opt.dataio.s3.aatsr;

import com.bc.ceres.core.VirtualDir;
import eu.esa.opt.dataio.s3.manifest.Manifest;
import eu.esa.opt.dataio.s3.slstr.SlstrLevel1ProductFactory;
import eu.esa.opt.dataio.s3.util.MetTxReader;
import eu.esa.opt.dataio.s3.util.S3NetcdfReader;
import org.esa.snap.core.dataio.geocoding.ComponentFactory;
import org.esa.snap.core.dataio.geocoding.ComponentGeoCoding;
import org.esa.snap.core.dataio.geocoding.ForwardCoding;
import org.esa.snap.core.dataio.geocoding.GeoChecks;
import org.esa.snap.core.dataio.geocoding.GeoRaster;
import org.esa.snap.core.dataio.geocoding.InverseCoding;
import org.esa.snap.core.dataio.geocoding.forward.TiePointBilinearForward;
import org.esa.snap.core.dataio.geocoding.inverse.TiePointInverse;
import org.esa.snap.core.datamodel.Band;
import org.esa.snap.core.datamodel.Product;
import org.esa.snap.core.datamodel.RasterDataNode;
import org.esa.snap.core.datamodel.TiePointGrid;
import org.esa.snap.core.util.ProductUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static eu.esa.opt.dataio.s3.util.S3Util.getFileFromVirtualDir;

/**
 * @author Sabine Embacher
 * @author Thomas Storm
 */
public class AatsrLevel1ProductFactory extends SlstrLevel1ProductFactory {

    private Product masterProduct;

    public AatsrLevel1ProductFactory(AatsrLevel1ProductReader productReader) {
        super(productReader);
    }

    @Override
    protected List<String> getFileNames(Manifest manifest) {
        final List<String> fileNames = manifest.getFileNames(new String[0]);
        fileNames.sort(String::compareTo);
        return fileNames;
    }

    @Override
    protected Product readProduct(String fileName, Manifest manifest, VirtualDir virtualDir) throws IOException {
        final Path file = getFileFromVirtualDir(fileName, virtualDir);
        if (file == null || !Files.exists(file)) {
            return null;
        }
        final S3NetcdfReader reader;
        if (fileName.equals("met_tx.nc")) {
            reader = new MetTxReader();
        } else {
            reader = new AatsrS3NetcdfReader();
            addSeparatingDimensions(reader.getSuffixesForSeparatingDimensions());
        }
        return reader.readProductNodes(file, null);
    }

    @Override
    protected Product findMasterProduct() {
        if (masterProduct != null) {
            return masterProduct;
        }
        masterProduct = findMasterProduct(getOpenProductList());
        return masterProduct;
    }

    @Override
    protected void setUncertaintyBands(Product product) {
        final Band[] bands = product.getBands();
        for (Band band : bands) {
            final String bandName = band.getName();
            final int last_ = bandName.lastIndexOf("_");
            final String uncertaintyBandName = bandName.substring(0, last_) + "_uncert" + bandName.substring(last_);
            if (product.containsBand(uncertaintyBandName)) {
                final Band uncertaintyBand = product.getBand(uncertaintyBandName);
                band.addAncillaryVariable(uncertaintyBand, "uncertainty");
            }
        }
    }

    @Override
    protected String getProductSpecificMetadataElementName() {
        return "atsrProductInformation";
    }

    @Override
    protected void setAutoGrouping(Product[] sourceProducts, Product targetProduct) {
        String bandGrouping = getAutoGroupingString(sourceProducts);
        targetProduct.setAutoGrouping("radiance_uncert_in:BT_uncert_in:" +
                                              "radiance_in:BT_in:" +
                                              "radiance_uncert_io:BT_uncert_io:" +
                                              "radiance_io:BT_io:" +
                                              "exception_in:exception_io:" +
                                              "x_i:y_i:" +
                                              "elevation_i:latitude_i:longitude_i:" +
                                              "specific_humidity:temperature_profile:" +
                                              "cloud_in_:cloud_io_:" +
                                              "bayes_in_:bayes_io_:" +
                                              "bayes_in_:bayes_io_:" +
                                              "pointing_in_:pointing_io_:" +
                                              "confidence_in_:confidence_io_:" +
                                              bandGrouping);
    }

    @Override
    protected void configureTargetNode(Band sourceBand, RasterDataNode targetNode) {
        if (targetNode.getName().matches("l\\w{2,3}itude_i[on]")) {
            targetNode.setValidPixelExpression(String.format("%s.raw != -999", targetNode.getName()));
        }
    }

    /**
     * Builds a TiePointGrid with AATSR-specific geometry and registers it with the
     * ProductCache so that {@link eu.esa.opt.dataio.s3.Sentinel3ProductReader#readTiePointGridRasterData}
     * can serve its data without any JAI image pipeline.
     * <p>
     * The crop offset used here is always zero (no trim needed for AATSR tie-point
     * grids), so {@code dataOffsetX = dataOffsetY = 0} is passed to
     * {@link #registerTpgWithCache}.
     */
    @Override
    protected RasterDataNode copyTiePointGrid(Band sourceBand, Product targetProduct, double sourceStartOffset,
                                              double sourceTrackOffset, short[] sourceResolutions) {
        final String tpgName   = sourceBand.getName();
        final int gridWidth    = sourceBand.getRasterWidth();
        final int gridHeight   = sourceBand.getRasterHeight();

        final short[] referenceResolutions = getReferenceResolutions();
        final int subSamplingX = sourceResolutions[0] / referenceResolutions[0];
        final int subSamplingY = sourceResolutions[1] / referenceResolutions[1];
        final double[] tiePointGridOffsets = getTiePointGridOffsets(sourceStartOffset, sourceTrackOffset, subSamplingX, subSamplingY);

        final TiePointGrid tiePointGrid = new TiePointGrid(tpgName, gridWidth, gridHeight,
                tiePointGridOffsets[0], tiePointGridOffsets[1],
                subSamplingX, subSamplingY);

        final String unit = sourceBand.getUnit();
        tiePointGrid.setUnit(unit);
        if (unit != null && unit.toLowerCase().contains("degree")) {
            tiePointGrid.setDiscontinuity(TiePointGrid.DISCONT_AUTO);
        }
        tiePointGrid.setDescription(sourceBand.getDescription());

        if (("latitude_tx".equals(tpgName) || "longitude_tx".equals(tpgName)) && !sourceBand.isNoDataValueUsed()) {
            tiePointGrid.setGeophysicalNoDataValue(-9.99999999E8);
            tiePointGrid.setNoDataValueUsed(true);
        } else {
            tiePointGrid.setGeophysicalNoDataValue(sourceBand.getGeophysicalNoDataValue());
            tiePointGrid.setNoDataValueUsed(sourceBand.isNoDataValueUsed());
        }
        targetProduct.addTiePointGrid(tiePointGrid);

        registerTpgWithCache(tpgName, sourceBand, 0, 0, gridWidth, gridHeight);

        return tiePointGrid;
    }

    protected double[] getTiePointGridOffsets(double tpStartOffset, double tpTrackOffset,
                                              int subSamplingX, int subSamplingY) {
        double[] tiePointGridOffsets = new double[2];
        final double referenceTrackOffset = getReferenceTrackOffset();
        final double referenceStartOffset = getReferenceStartOffset();
        tiePointGridOffsets[0] = referenceTrackOffset - ((tpTrackOffset - 1) * subSamplingX);
        tiePointGridOffsets[1] = (tpStartOffset - 1) * subSamplingY - referenceStartOffset + 1;
        return tiePointGridOffsets;
    }

    @Override
    protected void setGeoCoding(Product targetProduct) throws IOException {
// TODO https://senbox.atlassian.net/browse/SIIITBX-394
// Not setting GeoCoding. We can't get a good geolocation with the tie-points and the geo-location bands are not usable
// because they contain fill_values.

        final String lonVariableName = "longitude_tx";
        final String latVariableName = "latitude_tx";
        final TiePointGrid lonGrid = targetProduct.getTiePointGrid(lonVariableName);
        final TiePointGrid latGrid = targetProduct.getTiePointGrid(latVariableName);
        if (lonGrid == null || latGrid == null) {
            return;
        }

        final double[] longitudes = loadTiePointData(lonVariableName);
        final double[] latitudes = loadTiePointData(latVariableName);
        final GeoRaster geoRaster = new GeoRaster(longitudes, latitudes, lonVariableName, latVariableName,
                                                  lonGrid.getGridWidth(), lonGrid.getGridHeight(),
                                                  targetProduct.getSceneRasterWidth(), targetProduct.getSceneRasterHeight(), 1.0,
                                                  lonGrid.getOffsetX(), lonGrid.getOffsetY(),
                                                  lonGrid.getSubSamplingX(), lonGrid.getSubSamplingY());

        final ForwardCoding forward = ComponentFactory.getForward(TiePointBilinearForward.KEY);
        final InverseCoding inverse = ComponentFactory.getInverse(TiePointInverse.KEY);

        final ComponentGeoCoding sceneGeoCoding = new ComponentGeoCoding(geoRaster, forward, inverse, GeoChecks.ANTIMERIDIAN);
        sceneGeoCoding.initialize();

        targetProduct.setSceneGeoCoding(sceneGeoCoding);

    }

    @Override
    protected void setBandGeoCodings(Product product) {
        // empty implementation to prevent using pixel-based GeoCodings for AATSR.
        // They are not usable due to no-data in the bands.
    }

    @Override
    protected void setTimeCoding(Product targetProduct, VirtualDir virtualDir) throws IOException {
        setTimeCoding(targetProduct, virtualDir, "time_in.nc", "time_stamp_i");
    }

    protected short[] getResolutions(String gridIndex) {
        short[] resolutions;
        if (gridIndex.startsWith("i")) {
            resolutions = new short[]{1000, 1000};
        } else if (gridIndex.startsWith("t")) {
            resolutions = new short[]{16000, 16000};
        } else {
            resolutions = new short[]{500, 500};
        }
        return resolutions;
    }

    static Product findMasterProduct(List<Product> openProductList) {
        int maxWidth = 0;
        int maxHeight = 0;
        Product masterProduct = null;
        for (Product product : openProductList) {
            final int width = product.getSceneRasterWidth();
            final int height = product.getSceneRasterHeight();
            if (width > maxWidth || height > maxHeight) {
                masterProduct = product;
                maxWidth = Math.max(maxWidth, width);
                maxHeight = Math.max(maxHeight, height);
            }
        }
        return masterProduct;
    }


    @Override
    protected RasterDataNode addSpecialNode(Product masterProduct, Band sourceBand, Product targetProduct) {
        final String sourceBandName = sourceBand.getName();
        final String gridIndex = getAatsrGridIndex(sourceBandName);

        final Double sourceStartOffset = getStartOffset(gridIndex);
        final Double sourceTrackOffset = getTrackOffset(gridIndex);

        if (sourceStartOffset != null && sourceTrackOffset != null && gridIndex.startsWith("t")) {
            final short[] sourceResolutions = getResolutions(gridIndex);
            return copyTiePointGrid(sourceBand, targetProduct, sourceStartOffset, sourceTrackOffset, sourceResolutions);
        }

        final Band targetBand = new Band(sourceBandName,
                sourceBand.getDataType(),
                sourceBand.getRasterWidth(),
                sourceBand.getRasterHeight());

        targetProduct.addBand(targetBand);
        ProductUtils.copyRasterDataNodeProperties(sourceBand, targetBand);

        return targetBand;
    }

    private static final Set<String> AATSR_GRID_INDEXES = Set.of(
            "an", "ao", "bn", "bo", "cn", "co",
            "in", "io", "fn", "fo",
            "tn", "to", "tx",
            "i", "t"
    );

    private static String getAatsrGridIndex(String bandName) {
        final String[] nameParts = bandName.split("_");
        final int lastPartIndex = nameParts.length - 1;

        int firstIndexOfPartWithTwoLetters = -1;
        for (int ii = lastPartIndex; ii >= 0; ii--) {
            if (AATSR_GRID_INDEXES.contains(nameParts[ii])) {
                return nameParts[ii];
            }
            if (firstIndexOfPartWithTwoLetters < 0 && nameParts[ii].length() == 2) {
                firstIndexOfPartWithTwoLetters = ii;
            }
        }

        if (firstIndexOfPartWithTwoLetters >= 0) {
            return nameParts[firstIndexOfPartWithTwoLetters];
        }

        if (nameParts[lastPartIndex].length() > 1) {
            return nameParts[lastPartIndex].substring(nameParts[lastPartIndex].length() - 2);
        }

        return nameParts[lastPartIndex];
    }
}
