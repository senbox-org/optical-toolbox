package eu.esa.opt.dataio.spot;

import com.bc.ceres.core.runtime.internal.IOHelper;
import org.esa.snap.core.datamodel.GeoCoding;
import org.esa.snap.core.metadata.MetadataInspector;
import org.esa.snap.engine_utilities.utils.TestUtil;
import org.junit.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

/**
 * Created by jcoravu on 21/1/2020.
 */
public class SpotTake5MetadataInspectorTest {

    private static final String PRODUCTS_FOLDER = "_spot" + IOHelper.SEPARATOR;

    public SpotTake5MetadataInspectorTest() {
    }

    @Test
    public void testMetadataInspector() throws URISyntaxException, IOException {
        assumeTrue(TestUtil.testdataAvailable());

        final Path productFile = TestUtil.getTestFile(PRODUCTS_FOLDER + "SPOT4_HRVIR1_XS_20130608_N1_TUILE_EArgentinaD0000B0000.xml");

        SpotTake5MetadataInspector metadataInspector = new SpotTake5MetadataInspector();
        MetadataInspector.Metadata metadata = metadataInspector.getMetadata(productFile);
        assertNotNull(metadata);
        assertEquals(4000, metadata.getProductWidth());
        assertEquals(3750, metadata.getProductHeight());

        GeoCoding geoCoding = metadata.getGeoCoding();
        assertNotNull(geoCoding);

        assertNotNull(metadata.getBandList());
        assertEquals(5, metadata.getBandList().size());
        assertTrue(metadata.getBandList().contains("XS1"));
        assertTrue(metadata.getBandList().contains("XS2"));
        assertTrue(metadata.getBandList().contains("XS3"));
        assertTrue(metadata.getBandList().contains("SWIR"));
        assertTrue(metadata.getBandList().contains("MASK_SATURATION"));

        assertNotNull(metadata.getMaskList());
        assertEquals(4, metadata.getMaskList().size());
    }
}
