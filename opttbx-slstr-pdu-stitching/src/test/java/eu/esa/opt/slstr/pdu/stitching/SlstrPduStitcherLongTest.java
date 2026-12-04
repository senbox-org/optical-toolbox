package eu.esa.opt.slstr.pdu.stitching;

import com.bc.ceres.core.ProgressMonitor;
import com.bc.ceres.core.runtime.internal.IOHelper;
import org.esa.snap.dataio.netcdf.NetCdfActivator;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * @author Tonio Fincke
 */
public class SlstrPduStitcherLongTest {

    static {
        NetCdfActivator.activate();
    }

    public Path tempFolder = IOHelper.createATempDir();

    @Test
    public void testStitchPDUs_AllSlstrL1BProductFiles() throws Exception {
        final Path targetDirectory = tempFolder.resolve("AllSlstrL1BProductFiles");

        final Path[] slstrFiles = TestUtils.getSlstrFiles();
        final Path stitchedProductFile = SlstrPduStitcher.createStitchedSlstrL1BFile(targetDirectory, slstrFiles,
                null, ProgressMonitor.NULL);
        assertNotNull(stitchedProductFile);
        final Path stitchedProductFileParentDirectory = stitchedProductFile.getParent();
        assert (Files.exists(stitchedProductFileParentDirectory.resolve("xfdumanifest.xml")));
        assert (Files.exists(stitchedProductFileParentDirectory.resolve("F1_BT_io.nc")));
        assert (Files.exists(stitchedProductFileParentDirectory.resolve("met_tx.nc")));
        assert (Files.exists(stitchedProductFileParentDirectory.resolve("viscal.nc")));
        assertEquals(targetDirectory, stitchedProductFileParentDirectory.getParent());
    }

}