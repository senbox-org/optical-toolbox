package eu.esa.opt.dataio.s2.l1c;

import com.bc.ceres.annotation.STTM;
import com.bc.ceres.core.runtime.internal.IOHelper;
import com.bc.ceres.core.runtime.internal.UrlHelper;
import eu.esa.opt.dataio.s2.ECMWFTReader;
import org.esa.snap.core.datamodel.TiePointGrid;
import org.esa.snap.core.util.io.FileUtils;
import org.esa.snap.runtime.LogUtils4Tests;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

public class ECMWFReaderTest {

    @BeforeClass
    public static void setupLogger() throws Exception {
        LogUtils4Tests.initLogger();
    }

    @Test
    @STTM("SNAP-3572")
    public void testECMWFReader() throws IOException {
        // updated test following changes by SNAP-3572
        final URL urlToTheTestClass = ECMWFReaderTest.class.getResource("/eu/esa/opt/dataio/s2/auxdata");
        assertNotNull(urlToTheTestClass);
        final Path testClasseDir = UrlHelper.urlToFile(urlToTheTestClass);
        assertNotNull(testClasseDir);
        final Path cacheDirECMWFTest = testClasseDir.resolve("aux_ecmwf");
        // remove temporary folder, if exists
        if (Files.exists(cacheDirECMWFTest)) {
            FileUtils.deleteTree(cacheDirECMWFTest);
        }
        if (!IOHelper.createDirectory(cacheDirECMWFTest)) {
            fail("Unable to create test cache directory to test ECMWFT reader:" + cacheDirECMWFTest);
        }
        IOHelper.deleteOnExit(cacheDirECMWFTest);
        final Path dataPath = testClasseDir.resolve("AUX_ECMWFT");
        ECMWFTReader readerPlugin = new ECMWFTReader(dataPath, cacheDirECMWFTest, "");
        List<TiePointGrid> ecmwfGrids = readerPlugin.getECMWFGrids();
        assertNotNull(ecmwfGrids);
        assertEquals(5, ecmwfGrids.size());
        
        TiePointGrid tiePointGrid_total_column_water_vapour = ecmwfGrids.get(0);
        assertEquals(1220.0, tiePointGrid_total_column_water_vapour.getSubSamplingX(), 4);
        assertEquals(1220.0, tiePointGrid_total_column_water_vapour.getSubSamplingY(), 4);
        float pixelValue = tiePointGrid_total_column_water_vapour.getPixelFloat(700, 772);
        assertEquals(12.913931f, pixelValue, 0.1);
        pixelValue = tiePointGrid_total_column_water_vapour.getPixelFloat(3668, 6460);
        assertEquals(16.69695, pixelValue, 0.1);
        pixelValue = tiePointGrid_total_column_water_vapour.getPixelFloat(9300, 3492);
        assertEquals(12.447721f, pixelValue, 0.1);
        pixelValue = tiePointGrid_total_column_water_vapour.getPixelFloat(10276, 10540);
        assertEquals(15.901403f, pixelValue, 0.1);

        TiePointGrid tiePointGrid_total_column_ozone = ecmwfGrids.get(1);
        assertEquals(1220.0, tiePointGrid_total_column_ozone.getSubSamplingX(), 4);
        assertEquals(1220.0, tiePointGrid_total_column_ozone.getSubSamplingY(), 4);
        pixelValue = tiePointGrid_total_column_ozone.getPixelFloat(700, 772);
        assertEquals(0.005749957f, pixelValue, 0.0001);
        pixelValue = tiePointGrid_total_column_ozone.getPixelFloat(3668, 6460);
        assertEquals(0.005775377f, pixelValue, 0.0001);
        pixelValue = tiePointGrid_total_column_ozone.getPixelFloat(9300, 3492);
        assertEquals(0.005737951f, pixelValue, 0.0001);
        pixelValue = tiePointGrid_total_column_ozone.getPixelFloat(10276, 10540);
        assertEquals(0.005794613f, pixelValue, 0.0001);

        TiePointGrid tiePointGrid_mean_sea_level_pressure = ecmwfGrids.get(2);
        assertEquals(1220.0, tiePointGrid_mean_sea_level_pressure.getSubSamplingX(), 4);
        assertEquals(1220.0, tiePointGrid_mean_sea_level_pressure.getSubSamplingY(), 4);
        pixelValue = tiePointGrid_mean_sea_level_pressure.getPixelFloat(700, 772);
        assertEquals(100860.1f, pixelValue, 0.1);
        pixelValue = tiePointGrid_mean_sea_level_pressure.getPixelFloat(3668, 6460);
        assertEquals(100774.3f, pixelValue, 0.1);
        pixelValue = tiePointGrid_mean_sea_level_pressure.getPixelFloat(9300, 3492);
        assertEquals(100841.4f, pixelValue, 0.1);
        pixelValue = tiePointGrid_mean_sea_level_pressure.getPixelFloat(10276, 10540);
        assertEquals(100753.3f, pixelValue, 0.1);

        TiePointGrid tiePointGrid_lat = ecmwfGrids.get(3);
        assertEquals(1220.0, tiePointGrid_lat.getSubSamplingX(), 4);
        assertEquals(1220.0, tiePointGrid_lat.getSubSamplingY(), 4);
        pixelValue = tiePointGrid_lat.getPixelFloat(700, 772);
        assertEquals(-33.5f, pixelValue, 0.1);
        pixelValue = tiePointGrid_lat.getPixelFloat(3668, 6460);
        assertEquals(-34.1f, pixelValue, 0.1);
        pixelValue = tiePointGrid_lat.getPixelFloat(9300, 3492);
        assertEquals(-33.8f, pixelValue, 0.1);
        pixelValue = tiePointGrid_lat.getPixelFloat(10276, 10540);
        assertEquals(-34.5f, pixelValue, 0.1);

        TiePointGrid tiePointGrid_lon = ecmwfGrids.get(4);
        assertEquals(1220.0, tiePointGrid_lon.getSubSamplingX(), 4);
        assertEquals(1220.0, tiePointGrid_lon.getSubSamplingY(), 4);
        pixelValue = tiePointGrid_lon.getPixelFloat(700, 772);
        assertEquals(22.1f, pixelValue, 0.1);
        pixelValue = tiePointGrid_lon.getPixelFloat(3668, 6460);
        assertEquals(22.5f, pixelValue, 0.1);
        pixelValue = tiePointGrid_lon.getPixelFloat(9300, 3492);
        assertEquals(23.0f, pixelValue, 0.1);
        pixelValue = tiePointGrid_lon.getPixelFloat(10276, 10540);
        assertEquals(23.1f, pixelValue, 0.1);
    }

}