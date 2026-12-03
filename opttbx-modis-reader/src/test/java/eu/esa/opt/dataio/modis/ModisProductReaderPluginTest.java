package eu.esa.opt.dataio.modis;

import com.bc.ceres.core.runtime.internal.IOHelper;
import org.esa.snap.core.dataio.ProductReader;
import org.esa.snap.core.util.ProductUtils;
import org.esa.snap.core.util.io.SnapFileFilter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ModisProductReaderPluginTest {

    private ModisProductReaderPlugIn plugIn;
    private Path testFile;

    @Test
    public void testInputTypes() {
        final Class[] inputTypes = plugIn.getInputTypes();
        assertNotNull(inputTypes);
        assertEquals(2, inputTypes.length);
        assertEquals(String.class, inputTypes[0]);
        assertEquals(Path.class, inputTypes[1]);
    }

    @Test
    public void testCreateReaderInstance() {
        final ProductReader readerInstance = plugIn.createReaderInstance();
        assertNotNull(readerInstance);
        assertTrue(readerInstance instanceof ModisProductReader);
    }

    @Test
    public void testGetDefaultFileExtension() {
        final String[] defaultFileExtensions = plugIn.getDefaultFileExtensions();
        assertNotNull(defaultFileExtensions);
        assertEquals(1, defaultFileExtensions.length);
        assertEquals(".hdf", defaultFileExtensions[0]);
    }

    @Test
    public void testGetDescription() {
        String description = plugIn.getDescription(Locale.getDefault());
        assertNotNull(description);
        assertEquals("MODIS HDF4 Data Products", description);

        description = plugIn.getDescription(null);
        assertNotNull(description);
        assertEquals("MODIS HDF4 Data Products", description);
    }

    @Test
    public void testGetFormatNames() {
        final String[] formatNames = plugIn.getFormatNames();
        assertNotNull(formatNames);
        assertEquals(1, formatNames.length);
        assertEquals("MODIS", formatNames[0]);
    }

    @Test
    public void testHasHdfFileExtension() {
        assertFalse(ModisProductReaderPlugIn.hasHdfFileExtension(null));
        assertFalse(ModisProductReaderPlugIn.hasHdfFileExtension(Path.of("tonio_und.tom")));
        assertTrue(ModisProductReaderPlugIn.hasHdfFileExtension(Path.of("I_am_but.hdf")));
    }

    @Test
    public void testGetProductFileFilter() {
        final SnapFileFilter productFileFilter = plugIn.getProductFileFilter();
        assertNotNull(productFileFilter);

        assertEquals("MODIS", productFileFilter.getFormatName());
        assertEquals(".hdf", productFileFilter.getDefaultExtension());
        assertEquals("MODIS HDF4 Data Products (*.hdf)", productFileFilter.getDescription());
    }

    @Test
    public void testIsValidInputFile_nullFile() {
        assertFalse(ModisProductReaderPlugIn.isValidInputFile(null));
    }

    @Test
    public void testIsValidInputFile_notExistingFile() {
        assertFalse(ModisProductReaderPlugIn.isValidInputFile(Path.of("I/don/not/exist.hdf")));
    }

    @Test
    public void testIsValidInputFile_nonHdfFile() throws IOException {
        testFile = IOHelper.createATempDir().resolve("I_do_exist.txt");
        if (!IOHelper.createFile(testFile)) {
            fail("unable to create TestFile");
        }

        assertFalse(ModisProductReaderPlugIn.isValidInputFile(testFile));
    }

    @Test
    public void testIsValidInputFile_hdfFile() throws IOException {
        testFile = IOHelper.createATempDir().resolve("I_do_exist.hdf");
        if (!IOHelper.createFile(testFile)) {
            fail("unable to create TestFile");
        }

        assertTrue(ModisProductReaderPlugIn.isValidInputFile(testFile));
    }

    @Before
    public void setUp() {
        plugIn = new ModisProductReaderPlugIn();
    }

    @After
    public void tearDown() {
        if (testFile != null) {
            if (!IOHelper.delete(testFile)) {
                fail("unable to delete test file");
            }
        }
    }
}
