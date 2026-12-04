package eu.esa.opt.dataio.worldview2esa.metadata;

import com.bc.ceres.core.runtime.internal.IOHelper;
import eu.esa.opt.dataio.worldview2esa.WorldView2ESAMetadataInspector;
import org.esa.snap.core.metadata.MetadataInspector;
import org.esa.snap.engine_utilities.utils.TestUtil;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

/**
 * @author Denisa Stefanescu
 */
public class WorldView2ESAMetadataInspectorTest {
    private String productsFolder = "_worldView" + IOHelper.SEPARATOR;

    @Test
    public void testWorldView2ESAMetadataInspector() {
        assumeTrue(TestUtil.testdataAvailable());

        final Path file = TestUtil.getTestFile(productsFolder + "WV2_OPER_WV-110__2A_20110525T095346_N44-248_E023-873_4061.SIP" + IOHelper.SEPARATOR + "WV2_OPER_WV-110__2A_20110525T095346_N44-248_E023-873_4061.MD.XML");

        assertNotNull(file);
        try {
            WorldView2ESAMetadataInspector metadataInspector = new WorldView2ESAMetadataInspector();
            MetadataInspector.Metadata metadata =  metadataInspector.getMetadata(file);

            assertNotNull(metadata);

            assertEquals(32768, metadata.getProductWidth());
            assertEquals(16384, metadata.getProductHeight());
            assertNotNull(metadata.getGeoCoding());

            assertNotNull(metadata.getBandList());
            assertEquals(9, metadata.getBandList().size());
            assertTrue(metadata.getBandList().contains("Coastal"));
            assertTrue(metadata.getBandList().contains("Yellow"));
            assertTrue(metadata.getBandList().contains("Red Edge"));
            assertTrue(metadata.getBandList().contains("Pan"));

            assertEquals(0, metadata.getMaskList().size());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
