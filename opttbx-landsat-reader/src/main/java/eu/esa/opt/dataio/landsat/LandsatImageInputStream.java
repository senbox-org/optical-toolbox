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

package eu.esa.opt.dataio.landsat;

import org.esa.snap.core.util.ImageUtils;

import javax.imageio.stream.ImageInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The class <code>LandsatImageInputStream</code> is used to store the inputstream of the Landsat TM data
 * Purpose: Other than the ImageInputstream the standard inputstream
 * and the zipinputstream doesn't save the length of the stream
 * in the object. The inputstream length helps to identify the header file.
 *
 * @author Christian Berwanger (ai0263@umwelt-campus.de)
 */

public final class LandsatImageInputStream {

    private ImageInputStream imageInputStream = null;
    private final long length;

    /**
     * @param stream
     * @param length
     */

    public LandsatImageInputStream(final ImageInputStream stream, final long length) {
        imageInputStream = stream;
        this.length = length;
    }

    /**
     * @param file
     * @throws FileNotFoundException
     * @throws IOException
     */
    public LandsatImageInputStream(Path file) throws
            IOException {
        imageInputStream = ImageUtils.getImageInputStream(file);
        length = Files.size(file);
    }

    /**
     * @return ImageInputStream inputStream
     */

    public final ImageInputStream getImageInputStream() {
        return imageInputStream;
    }

    /**
     * @return length of the ImageInputStream
     */
    public final long length() {
        return length;
    }

    /**
     * closes the imageInputStream
     *
     * @throws IOException
     */

    public final void close() throws
            IOException {
        imageInputStream.close();
    }

}
