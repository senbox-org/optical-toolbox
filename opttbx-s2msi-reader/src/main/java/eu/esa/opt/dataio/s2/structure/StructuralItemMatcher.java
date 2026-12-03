/*
 * Copyright (C) 2014-2015 CS-SI (foss-contact@thor.si.c-s.fr)
 * Copyright (C) 2013-2015 Brockmann Consult GmbH (info@brockmann-consult.de)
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

package eu.esa.opt.dataio.s2.structure;

import com.bc.ceres.core.runtime.internal.IOHelper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

public class StructuralItemMatcher {

    public static boolean matches(List<StructuralItem> aList, Path our_dir) {
        assert Files.exists(our_dir);
        for (StructuralItem aStructuralItem : aList) {
            final Collection<String> result = IOHelper.list(our_dir, aStructuralItem);
            if (!aStructuralItem.isOptional()) {
                if (result == null) {
                    return false;
                }
            }
        }
        return true;
    }
}
