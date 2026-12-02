/*
 * Copyright (C) 2010 Brockmann Consult GmbH (info@brockmann-consult.de)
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

package eu.esa.opt.dataio.landsat.fast;

import com.bc.ceres.core.runtime.internal.IOHelper;
import eu.esa.opt.dataio.landsat.AbstractLandsatImageSources;
import eu.esa.opt.dataio.landsat.LandsatTMFile;
import eu.esa.opt.dataio.landsat.LandsatUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;


/**
 * The class <code>LandsatFASTImageSources</code> is used to store the data of the raw data sources of a Landsat 5 TM Fast format product
 *
 * @author Christian Berwanger (ai0263@umwelt-campus.de)
 */
public final class Landsat5FASTImageSources extends AbstractLandsatImageSources {


    /**
     * @param file
     * @throws ZipException
     * @throws IOException
     */
    public Landsat5FASTImageSources(final LandsatTMFile file) throws
            IOException {
        super(file);
        setImageLocations();
    }

    /**
     * finds the image files by searching the file names ...
     */
    @Override
    protected final void setImageFiles() {
        final Pattern bandFilenamePattern = Pattern.compile("band[\\d].dat");

        final Path folder = file.getFileLocation();
        final Collection<Path> filesInFolder = IOHelper.listFiles(folder, file -> Files.isRegularFile(file) && bandFilenamePattern.matcher(file.getFileName().toString().toLowerCase()).matches());
        if (filesInFolder == null) {
            return;
        }
        Arrays.sort(filesInFolder.toArray());
        imageSources = filesInFolder.toArray();
    }

    /**
     * @throws IOException
     */
    @Override
    protected final void setImageZipEntries() throws IOException {
        final Path folder = file.getInputFile();
        ZipFile zipFolder = new ZipFile(folder.toFile());
        final Enumeration enumeration = zipFolder.entries();
        ZipEntry zipEntry;
        List<ZipEntry> tempSource = new ArrayList<ZipEntry>();
        final Pattern bandFilenamePattern = Pattern.compile("band[\\d]");

        while (enumeration.hasMoreElements()) {
            zipEntry = (ZipEntry) enumeration.nextElement();
            if (bandFilenamePattern.matcher(LandsatUtils.getZipEntryFileName(zipEntry).toLowerCase()).matches()) {
                tempSource.add(zipEntry);
            }
        }
        Collections.sort(tempSource, new Comparator<ZipEntry>() {
            public int compare(ZipEntry entry1, ZipEntry entry2) {
                String entry1FileName = LandsatUtils.getZipEntryFileName(entry1);
                String entry2FileName = LandsatUtils.getZipEntryFileName(entry2);
                return entry1FileName.compareTo(entry2FileName);
            }
        });
        imageSources = tempSource.toArray();
    }
}
