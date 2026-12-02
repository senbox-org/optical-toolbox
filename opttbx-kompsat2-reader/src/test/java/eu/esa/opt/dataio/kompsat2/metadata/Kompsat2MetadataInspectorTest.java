package eu.esa.opt.dataio.kompsat2.metadata;

import com.bc.ceres.core.runtime.internal.IOHelper;
import eu.esa.opt.dataio.kompsat2.Kompsat2MetadataInspector;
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
public class Kompsat2MetadataInspectorTest {

    private String productsFolder = "_kompsat" + IOHelper.SEPARATOR;

    public Kompsat2MetadataInspectorTest() {
    }

    @Test
    public void testKompsatMetadataInspector() throws IOException {
        assumeTrue(TestUtil.testdataAvailable());
        Path file = TestUtil.getTestFile(productsFolder + "KO2_OPER_MSC_MUL_1G_20110920T013201_20110920T013203_027459_1008_0892_0001.SIP" + IOHelper.SEPARATOR +
                                                 "KO2_OPER_MSC_MUL_1G_20110920T013201_20110920T013203_027459_1008_0892_0001.MD.XML");
        assertNotNull(file);

        Kompsat2MetadataInspector metadataInspector = new Kompsat2MetadataInspector();
        MetadataInspector.Metadata metadata = metadataInspector.getMetadata(file);
        assertNotNull(metadata);
        assertEquals(18172, metadata.getProductWidth());
        assertEquals(18808, metadata.getProductHeight());

        assertNotNull(metadata.getGeoCoding());

        assertNotNull(metadata.getBandList());
        assertEquals(5, metadata.getBandList().size());
        assertTrue(metadata.getBandList().contains("MS1"));
        assertTrue(metadata.getBandList().contains("PAN"));

        assertNotNull(metadata.getMaskList());
        assertEquals(0, metadata.getMaskList().size());
    }
}
