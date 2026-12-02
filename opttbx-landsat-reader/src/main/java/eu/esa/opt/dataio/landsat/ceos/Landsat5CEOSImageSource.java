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

package eu.esa.opt.dataio.landsat.ceos;

import com.bc.ceres.core.runtime.internal.IOHelper;
import eu.esa.opt.dataio.landsat.AbstractLandsatImageSources;
import eu.esa.opt.dataio.landsat.LandsatTMFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.regex.Pattern;
import java.util.zip.ZipException;

/**
 * @author cberwang
 */
public final class Landsat5CEOSImageSource extends AbstractLandsatImageSources {

    /**
     * @throws ZipException
     * @throws IOException
     */
    public Landsat5CEOSImageSource(final LandsatTMFile file) throws
            ZipException,
            IOException {
        super(file);
        setImageLocations();
    }

    @Override
    protected final void setImageFiles() {
        final Path folder = file.getFileLocation();
        final Collection<Path> files = IOHelper.listFiles(folder, file -> {
            Pattern bandFilenamePattern = Pattern.compile("dat_0[\\d].001");
            return Files.isRegularFile(file) && bandFilenamePattern.matcher(file.getFileName().toString().toLowerCase()).matches();
        });
        if (files == null) {
            return;
        }
        Arrays.sort(files.toArray());
        imageSources = files.toArray();
    }

    @Override
    protected final void setImageZipEntries() throws IOException {

    }
}
