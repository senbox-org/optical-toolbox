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

package eu.esa.opt.dataio.s2;


import com.bc.ceres.annotation.STTM;
import com.bc.ceres.core.runtime.internal.UrlHelper;
import eu.esa.opt.dataio.s2.l1c.metadata.IL1cGranuleMetadata;
import eu.esa.opt.dataio.s2.l1c.metadata.IL1cProductMetadata;
import eu.esa.opt.dataio.s2.l1c.metadata.L1cMetadataFactory;
import eu.esa.opt.dataio.s2.l2a.metadata.IL2aProductMetadata;
import eu.esa.opt.dataio.s2.l2a.metadata.L2aMetadataFactory;
import eu.esa.opt.dataio.s2.ortho.filepatterns.S2OrthoGranuleDirFilename;
import org.esa.snap.engine_utilities.dataio.VirtualDirEx;
import org.junit.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Created by opicas-p on 24/06/2014.
 */
public class MetadataTest {


    /**
     * Test that if we have the (old) psd 12 root xml file, we can still parse it after update
     */
    @Test
    public void testUpdatePSD12RootXML() {
        URL url = getClass().getResource("l1c/metadata/S2A_OPER_MTD_SAFL1C_PDMC_20130621T120000_R065_V20091211T165928_20091211T170025.xml");
        Path psd12RootXmlFileName = null;
        try {
            assertNotNull(url);
            final Path file = UrlHelper.urlToFile(url);
            psd12RootXmlFileName = file;
            IL1cProductMetadata productMetadata = L1cMetadataFactory.createL1cProductMetadata(new VirtualPath(psd12RootXmlFileName.toString(), VirtualDirEx.build(file.getParent())));
            assertNotNull(productMetadata.getMetadataElement());
        } catch (IOException e) {
            org.junit.Assert.fail(e.getMessage());
            e.printStackTrace();
        } catch (ParserConfigurationException e) {
            org.junit.Assert.fail("Parser Configuration Exception in XML: " + psd12RootXmlFileName.getFileName().toString());
            e.printStackTrace();
        } catch (SAXException e) {
            org.junit.Assert.fail("SAX Exception in XML: " + psd12RootXmlFileName.getFileName().toString());
            e.printStackTrace();
        }
    }

    public IL1cProductMetadata getUserProduct() throws Exception
    {
        URL url = getClass().getResource("l1c/metadata/S2A_OPER_MTD_SAFL1C_PDMC_20130621T120000_R065_V20091211T165928_20091211T170025.xml");
        Path psd12RootXmlFileName = null;

        assertNotNull(url);
        final Path file = UrlHelper.urlToFile(url);
        psd12RootXmlFileName = file;

        return L1cMetadataFactory.createL1cProductMetadata(new VirtualPath(psd12RootXmlFileName.toString(), VirtualDirEx.build(file.getParent())));
    }

    public IL1cGranuleMetadata getTileProduct() throws Exception
    {
        URL url = getClass().getResource("l1c/metadata/S2A_OPER_MTD_L1C_TL_CGS1_20130621T120000_A000065_T14SLF.xml");
        Path tilePath;

        assertNotNull(url);
        final Path file = UrlHelper.urlToFile(url);
        tilePath = file;

        return L1cMetadataFactory.createL1cGranuleMetadata(new VirtualPath(tilePath.toString(), VirtualDirEx.build(file.getParent())), null);
    }

    @Test
    public void test2() {
        URL url = getClass().getResource("l1c/metadata/S2A_OPER_MTD_SAFL1C_PDMC_20130621T120000_R065_V20091211T165928_20091211T170025.xml");
        Path psd12RootXmlFileName = null;
        try {
            assertNotNull(url);
            final Path file = UrlHelper.urlToFile(url);
            psd12RootXmlFileName = file;
            IL1cProductMetadata productMetadata = L1cMetadataFactory.createL1cProductMetadata(new VirtualPath(psd12RootXmlFileName.toString(), VirtualDirEx.build(file.getParent())));
            assertNotNull(productMetadata.getMetadataElement());
            String[] tiles = productMetadata.getTiles().toArray(new String[productMetadata.getTiles().size()]);
            assertEquals("S2A_OPER_MSI_L1C_TL_CGS1_20130621T120000_A000065_T14SLD_N01.01", tiles[0]);
            S2OrthoGranuleDirFilename gdir = S2OrthoGranuleDirFilename.create(tiles[0]);
            assertEquals("S2A_OPER_MTD_L1C_TL_CGS1_20130621T120000_A000065_T14SLD.xml", gdir.getMetadataFilename().name);
        } catch (IOException e) {
            org.junit.Assert.fail(e.getMessage());
            e.printStackTrace();
        } catch (ParserConfigurationException e) {
            org.junit.Assert.fail("Parser Configuration Exception in XML: " + psd12RootXmlFileName.getFileName().toString());
            e.printStackTrace();
        } catch (SAXException e) {
            org.junit.Assert.fail("SAX Exception in XML: " + psd12RootXmlFileName.getFileName().toString());
            e.printStackTrace();
        }

    }

    @Test
    public void test3() throws Exception
    {
        URL url = getClass().getResource("l1c/metadata/S2A_OPER_MTD_SAFL1C_PDMC_20130621T120000_R065_V20091211T165928_20091211T170025.xml");
        Path psd12RootXmlFileName = null;

        assertNotNull(url);
        final Path file = UrlHelper.urlToFile(url);
        psd12RootXmlFileName = file;
        IL1cProductMetadata productMetadata = L1cMetadataFactory.createL1cProductMetadata(new VirtualPath(psd12RootXmlFileName.toString(), VirtualDirEx.build(file.getParent())));

        assertNotNull(productMetadata);

        Collection<String> tiles = productMetadata.getTiles();

        for (String granuleName: tiles)
        {
            System.err.println(granuleName);
        }

    }

    @Test
    public void testTileProductsMetadataExistence() throws Exception
    {
        IL1cProductMetadata productMetadata = getUserProduct();

        Collection<String> tiles = productMetadata.getTiles();

        URL aUrl = getClass().getResource(
          "l1c/data/S2A_OPER_PRD_MSIL1C_PDMC_20130621T120000_R065_V20091211T165928_20091211T170025.SAFE");

        if(aUrl != null)
        {
            final Path baseDir = UrlHelper.urlToFile(aUrl);
            assertNotNull(baseDir);
            if(Files.exists(baseDir))
            {
                assertTrue(Files.exists(baseDir));
                assertTrue(Files.isDirectory(baseDir));

                for (String granuleName: tiles)
                {
                    final Path nestedMetadata = baseDir.resolve("GRANULE\\" + granuleName);
                    System.err.println(nestedMetadata.toAbsolutePath());
                    assertTrue(Files.exists(nestedMetadata));
                    assertTrue(Files.isDirectory(nestedMetadata));

                    S2OrthoGranuleDirFilename aGranuleDir = S2OrthoGranuleDirFilename.create(granuleName);
                    String theName = aGranuleDir.getMetadataFilename().name;

                    final Path nestedGranuleMetadata = baseDir.resolve("GRANULE\\" + granuleName + "\\" + theName);
                    assertTrue(Files.exists(nestedGranuleMetadata));
                    assertTrue(Files.isRegularFile(nestedGranuleMetadata));
                }
            }
        }
    }


    @Test
    public void testPopulateTileInfo() throws Exception
    {
        IL1cGranuleMetadata granuleMetadata = getTileProduct();

        assertNotNull(granuleMetadata);

        granuleMetadata.getTileGeometries();
    }


    @Test
    public void testPopulateOtherTileInfo() throws Exception
    {
        IL1cGranuleMetadata granule = getTileProduct();

        assertNotNull(granule);

        granule.getSunGrid();
        granule.getViewingAnglesGrid();
    }

    @Test
    @STTM("SNAP-3880")
    public void testGIP_HRTPARMetadataExistence() throws Exception
    {
        /**
         * PSD150 - GIP_HRTPAR added
         */
        URL url = getClass().getResource("l1c/metadata/S2C_MTD_MSIL1C.xml");
        Path psd150RootXmlFileName = null;
        try {
            assertNotNull(url);
            final Path file = UrlHelper.urlToFile(url);
            psd150RootXmlFileName = file;
            IL1cProductMetadata productMetadata = L1cMetadataFactory.createL1cProductMetadata(new VirtualPath(psd150RootXmlFileName.toString(), VirtualDirEx.build(file.getParent())));
            assertNotNull(productMetadata.getMetadataElement());
            assertEquals( Arrays.stream(productMetadata.getMetadataElement().getElement("Auxiliary_Data_Info").getElement("GIPP_List").getAttributes()).filter(e-> e.getData().getElemString().contains("GIP_HRTPAR")).count(),1);
        } catch (IOException e) {
            org.junit.Assert.fail(e.getMessage());
            e.printStackTrace();
        } catch (ParserConfigurationException e) {
            org.junit.Assert.fail("Parser Configuration Exception in XML: " + psd150RootXmlFileName.getFileName().toString());
            e.printStackTrace();
        } catch (SAXException e) {
            org.junit.Assert.fail("SAX Exception in XML: " + psd150RootXmlFileName.getFileName().toString());
            e.printStackTrace();
        }
    }

    @Test
    @STTM("SNAP-3880")
    public void testCAST_SHADOW_PERCENTAGEMetadataExistence() throws Exception
    {
        /**
         * PSD150 - DARK_FEATURE_PERCENTAGE replaced by CAST_SHADOW_PERCENTAGE
         */
        URL url = getClass().getResource("l2a/metadata/S2C_MTD_MSIL2A.xml");
        Path psd150RootXmlFileName = null;
        try {
            assertNotNull(url);
            final Path file = UrlHelper.urlToFile(url);
            psd150RootXmlFileName = file;
            IL2aProductMetadata productMetadata = L2aMetadataFactory.createL2aProductMetadata(new VirtualPath(psd150RootXmlFileName.toString(), VirtualDirEx.build(file.getParent())));
            assertNotNull(productMetadata.getMetadataElement());
            assertTrue( productMetadata.getMetadataElement().getElement("Quality_Indicators_Info").getElement("Image_Content_QI").containsAttribute("CAST_SHADOW_PERCENTAGE"));
            assertFalse( productMetadata.getMetadataElement().getElement("Quality_Indicators_Info").getElement("Image_Content_QI").containsAttribute("DARK_FEATURE_PERCENTAGE"));

        } catch (IOException e) {
            org.junit.Assert.fail(e.getMessage());
            e.printStackTrace();
        } catch (ParserConfigurationException e) {
            org.junit.Assert.fail("Parser Configuration Exception in XML: " + psd150RootXmlFileName.getFileName().toString());
            e.printStackTrace();
        } catch (SAXException e) {
            org.junit.Assert.fail("SAX Exception in XML: " + psd150RootXmlFileName.getFileName().toString());
            e.printStackTrace();
        }
    }

}
