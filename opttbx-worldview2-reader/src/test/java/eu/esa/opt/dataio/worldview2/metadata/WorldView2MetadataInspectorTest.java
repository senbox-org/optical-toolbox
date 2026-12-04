package eu.esa.opt.dataio.worldview2.metadata;

import com.bc.ceres.core.runtime.internal.IOHelper;
import eu.esa.opt.dataio.worldview2.WorldView2MetadataInspector;
import org.esa.snap.core.metadata.MetadataInspector;
import org.esa.snap.engine_utilities.utils.TestUtil;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

public class WorldView2MetadataInspectorTest {
    private String productsFolder = "_worldView" + IOHelper.SEPARATOR;

    @Test
    public void testWorldView2ESAMetadataInspector() {
        assumeTrue(TestUtil.testdataAvailable());

        final Path file = TestUtil.getTestFile(productsFolder + "ZON24_I200862_FL01-P369685/ZON24_README.XML");

        assertNotNull(file);
        try {
            WorldView2MetadataInspector metadataInspector = new WorldView2MetadataInspector();
            MetadataInspector.Metadata metadata =  metadataInspector.getMetadata(file);

            assertNotNull(metadata);

            assertEquals(9846, metadata.getProductWidth());
            assertEquals(20079, metadata.getProductHeight());
            assertNotNull(metadata.getGeoCoding());

            assertNotNull(metadata.getBandList());
            assertEquals(5, metadata.getBandList().size());
            assertTrue(metadata.getBandList().contains("Green"));
            assertTrue(metadata.getBandList().contains("NIR1"));
            assertTrue(metadata.getBandList().contains("Red"));
            assertTrue(metadata.getBandList().contains("Pan"));

            assertEquals(0, metadata.getMaskList().size());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
