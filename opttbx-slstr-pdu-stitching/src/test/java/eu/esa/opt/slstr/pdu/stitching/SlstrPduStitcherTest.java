package eu.esa.opt.slstr.pdu.stitching;

import com.bc.ceres.core.ProgressMonitor;
import com.bc.ceres.core.runtime.internal.IOHelper;
import org.junit.Test;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

/**
 * @author Tonio Fincke
 */
public class SlstrPduStitcherTest {

    public Path tempFolder = IOHelper.createATempDir();

    @Test
    public void testStitchPDUs_NotEmpty() throws IOException {
        final Path targetDirectory = tempFolder.resolve("StitchPDUs_NotEmpty");

        try {
            SlstrPduStitcher.createStitchedSlstrL1BFile(targetDirectory, new Path[0], null, ProgressMonitor.NULL);
            fail("Exception expected");
        } catch (Exception e) {
            assertEquals("No product files provided", e.getMessage());
        }
    }

    @Test
    public void testStitchPDUs_OnlyOneSlstrL1BProductFile() throws Exception {
        final Path targetDirectory = tempFolder.resolve("StitchPDUs_OnlyOneSlstrL1BProductFile");
        IOHelper.createDirectories(targetDirectory);

        final Path firstSlstrFile = TestUtils.getFirstSlstrFile();

        final Path stitchedProductFile = SlstrPduStitcher.createStitchedSlstrL1BFile(targetDirectory,
                new Path[]{firstSlstrFile}, null, ProgressMonitor.NULL);

        final Path slstrFileParentDirectory = firstSlstrFile.getParent();
        assertNotNull(stitchedProductFile);
        final Path stitchedProductFileParentDirectory = stitchedProductFile.getParent();
        assertEquals(slstrFileParentDirectory.getFileName(), stitchedProductFileParentDirectory.getFileName());
        assertEquals(targetDirectory, stitchedProductFileParentDirectory.getParent());
        final Collection<Path> files = IOHelper.listFiles(slstrFileParentDirectory);
        assertNotNull(files);
        for (Path slstrFile : files) {
            assert (Files.exists(stitchedProductFileParentDirectory.resolve(slstrFile.getFileName())));
        }
    }

    @Test
    public void testDecomposeSlstrName() throws URISyntaxException, PDUStitchingException {
        final SlstrPduStitcher.SlstrNameDecomposition firstSlstrNameDecomposition =
                SlstrPduStitcher.decomposeSlstrName("S3A_SL_1_RBT____20130707T153252_20130707T153752_20150217T183530_0299_158_182______SVL_O_NR_001.SEN3");

        Date startTime = new GregorianCalendar(2013, Calendar.JULY, 7, 15, 32, 52).getTime();
        Date stopTime = new GregorianCalendar(2013, Calendar.JULY, 7, 15, 37, 52).getTime();
        assertEquals(startTime, firstSlstrNameDecomposition.startTime);
        assertEquals(stopTime, firstSlstrNameDecomposition.stopTime);
        assertEquals("0299", firstSlstrNameDecomposition.duration);
        assertEquals("158", firstSlstrNameDecomposition.cycleNumber);
        assertEquals("182", firstSlstrNameDecomposition.relativeOrbitNumber);
        assertEquals("____", firstSlstrNameDecomposition.frameAlongTrackCoordinate);
        assertEquals("SVL", firstSlstrNameDecomposition.fileGeneratingCentre);
        assertEquals("O", firstSlstrNameDecomposition.platform);
        assertEquals("NR", firstSlstrNameDecomposition.timelinessOfProcessingWorkflow);
        assertEquals("001", firstSlstrNameDecomposition.baselineCollectionOrDataUsage);
    }

    @Test
    public void testCreateParentDirectoryNameOfStitchedFile() throws URISyntaxException, PDUStitchingException {
        SlstrPduStitcher.SlstrNameDecomposition[] decompositions = new SlstrPduStitcher.SlstrNameDecomposition[3];
        decompositions[0] = SlstrPduStitcher.decomposeSlstrName("S3A_SL_1_RBT____20130707T153252_20130707T153752_20150217T183530_0299_158_182______SVL_O_NR_001.SEN3");
        decompositions[1] = SlstrPduStitcher.decomposeSlstrName("S3A_SL_1_RBT____20130707T153752_20130707T154252_20150217T183530_0299_158_182______SVL_O_NR_001.SEN3");
        decompositions[2] = SlstrPduStitcher.decomposeSlstrName("S3A_SL_1_RBT____20130707T154252_20130707T154752_20150217T183537_0299_158_182______SVL_O_NR_001.SEN3");

        Date time = Calendar.getInstance().getTime();
        final String parentDirectoryNameOfStitchedFile =
                SlstrPduStitcher.createParentDirectoryNameOfStitchedFile(decompositions, time);

        final String now = new SimpleDateFormat("yyyyMMdd'T'HHmmss").format(time);
        assertEquals("S3A_SL_1_RBT____20130707T153252_20130707T154752_" + now + "_0299_158_182______SVL_O_NR_001.SEN3",
                parentDirectoryNameOfStitchedFile);
    }

    @Test
    public void testCollectFiles() throws IOException, URISyntaxException {
        List<String> ncFiles = new ArrayList<>();
        final Path[] slstrFiles = TestUtils.getSlstrFiles();
        for (Path slstrFile : slstrFiles) {
            SlstrPduStitcher.collectFiles(ncFiles, createXmlDocument(Files.newInputStream(slstrFile)));
        }

        assertEquals(3, ncFiles.size());
        assertEquals("met_tx.nc", ncFiles.get(0));
        assertEquals("viscal.nc", ncFiles.get(1));
        assertEquals("F1_BT_io.nc", ncFiles.get(2));
    }

    private static Document createXmlDocument(InputStream inputStream) throws IOException {
        final String msg = "Cannot create document from manifest XML file.";
        try {
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(inputStream);
        } catch (SAXException | ParserConfigurationException e) {
            throw new IOException(msg, e);
        }
    }

}