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

package eu.esa.opt.dataio.spot;

import java.nio.file.Files;
import java.nio.file.Path;

public class TestDataDir {
    public static boolean available() {
        return get() != null;
    }

    public static Path get() {
        Path dir = Path.of("./src/test/data/");
        if (!Files.exists(dir)) {
            dir = Path.of("./opttbx/opttbx-spot-vgt-reader/src/test/data/");
            if (!Files.exists(dir)) {
                return null;
            }
        }
        return dir;
    }

    public static Path get(String path) {
        final Path dir = get();
        if (dir != null) {
            return dir.resolve(path);
        } else {
            return Path.of(path);
        }
    }
}
