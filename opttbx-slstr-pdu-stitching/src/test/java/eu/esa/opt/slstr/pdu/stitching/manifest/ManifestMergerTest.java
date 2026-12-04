package eu.esa.opt.slstr.pdu.stitching.manifest;


import com.bc.ceres.core.runtime.internal.UrlHelper;
import eu.esa.opt.slstr.pdu.stitching.PDUStitchingException;
import eu.esa.opt.slstr.pdu.stitching.TestUtils;
import org.junit.Test;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * @author Tonio Fincke
 */
public class ManifestMergerTest {

    private static Path getManifestFile(String fileName) {
        final URL resource = ManifestMergerTest.class.getResource("/testing/manifest/" + fileName + "/xfdumanifest.xml");
        assertNotNull(resource);
        return UrlHelper.urlToFile(resource);
    }

    @Test
    public void testMergeManifests_OneFile() throws IOException, ParserConfigurationException, TransformerException, PDUStitchingException {
        final Path inputManifest = getManifestFile(TestUtils.FIRST_FILE_NAME);
        final Date now = Calendar.getInstance().getTime();
        final URL url = ManifestMergerTest.class.getResource("/testing/manifest");
        assertNotNull(url);
        final Path productDir = UrlHelper.urlToFile(url);
        ManifestMerger manifestMerger = new ManifestMerger();
        final Path manifestFile = manifestMerger.createMergedManifest(new Path[]{inputManifest}, now, productDir, 5000);
        assertTrue(Files.exists(manifestFile));
    }

    private static Path[] getManifestFiles() {
        return new Path[]{getManifestFile(TestUtils.FIRST_FILE_NAME),
                getManifestFile(TestUtils.SECOND_FILE_NAME),
                getManifestFile(TestUtils.THIRD_FILE_NAME)
        };
    }

    @Test
    public void testMergeManifests_MultipleFiles() throws IOException, ParserConfigurationException, TransformerException, PDUStitchingException {
        final Date now = Calendar.getInstance().getTime();
        final URL productDirURL = ManifestMergerTest.class.getResource("/testing/manifest");
        assertNotNull(productDirURL);
        final Path productDir = UrlHelper.urlToFile(productDirURL);
        ManifestMerger manifestMerger = new ManifestMerger();
        final Path manifestFile = manifestMerger.createMergedManifest(getManifestFiles(), now, productDir, 5000);
        assertTrue(Files.exists(manifestFile));
    }


}
