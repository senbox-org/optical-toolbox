package eu.esa.opt.dataio.landsat.geotiff;

import eu.esa.opt.dataio.landsat.geotiff.c1.CollectionOLILandsatQA;
import eu.esa.opt.dataio.landsat.geotiff.c2.Collection2OLILandsatQA;
import org.junit.Test;

import java.nio.file.Path;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Objects;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Created by obarrile on 02/01/2019.
 */
public class LandsatQAFactoryTest {
    @Test
    public void testPreCollectionQA() throws Exception {
        final Path testFile = getTestFile("test_L8C1L1_MTL.txt");
        LandsatQA landsatQA = LandsatQAFactory.create(testFile);
        assertTrue(landsatQA instanceof PreCollectionLandsatQA);
    }

    @Test
    public void testCollectionOLIQA() throws Exception {
        final Path testFile = getTestFile("LC08_L1TP_204030_20180226_20180226_01_T1_MTL.txt");
        LandsatQA landsatQA = LandsatQAFactory.create(testFile);
        assertTrue(landsatQA instanceof CollectionOLILandsatQA);
    }

    @Test
    public void testCollection2OLIQA() throws Exception {
        final Path testFile = getTestFile("LC08_L1TP_204030_20180226_20180226_02_T1_MTL.txt");
        LandsatQA landsatQA = LandsatQAFactory.create(testFile);
        assertTrue(landsatQA instanceof Collection2OLILandsatQA);
    }

    @Test
    public void testNoQA() throws Exception {
        final Path testFile = getTestFile("test_7_reproc_MTL.txt");
        LandsatQA landsatQA = LandsatQAFactory.create(testFile);
        assertNull(landsatQA);
    }

    private Path getTestFile(String name) throws URISyntaxException {
        URL url = getClass().getResource(name);
        URI uri = new URI(Objects.requireNonNull(url).toString());
        return Path.of(uri);
    }
}
