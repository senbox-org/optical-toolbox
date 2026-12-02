package eu.esa.opt.dataio.landsat;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertTrue;

public class TestUtil {

    private static final String[] DIRS_TO_CHECK = new String[]{".", "optical-toolbox", "opttbx-landsat-reader", "optical-toolbox/opttbx-landsat-reader"};
    private static final String REL_PATH_TEST_RESOURCES = "src/test/resources/eu/esa/opt/dataio/landsat/";

    public static Path getTestFile(String file) {
        final Path testTgz = getTestFileOrDirectory(file);
        assertTrue(Files.isRegularFile(testTgz));
        return testTgz;
    }

    public static Path getTestDirectory(String file) {
        final Path testTgz = getTestFileOrDirectory(file);
        assertTrue(Files.isDirectory(testTgz));
        return testTgz;
    }

    private static Path getTestFileOrDirectory(String file) {
        String relFilePath = REL_PATH_TEST_RESOURCES + file;
        for (String dirPath : DIRS_TO_CHECK) {
            final Path currentDir = Path.of(dirPath);
            final Path currentFile = currentDir.resolve(relFilePath);
            if(Files.exists(currentFile)) {
                return currentFile;
            }

        }
        return null;
    }
}
