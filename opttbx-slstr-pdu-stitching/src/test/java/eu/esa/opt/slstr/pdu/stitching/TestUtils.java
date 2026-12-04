package eu.esa.opt.slstr.pdu.stitching;

import com.bc.ceres.core.runtime.internal.UrlHelper;

import java.net.URL;
import java.nio.file.Path;

/**
 * @author Tonio Fincke
 */
public class TestUtils {

    public static String FIRST_FILE_NAME =
            "S3A_SL_1_RBT____20130707T153252_20130707T153752_20150217T183530_0299_158_182______SVL_O_NR_001.SEN3";
    public static String SECOND_FILE_NAME =
            "S3A_SL_1_RBT____20130707T153752_20130707T154252_20150217T183530_0299_158_182______SVL_O_NR_001.SEN3";
    public static String THIRD_FILE_NAME =
            "S3A_SL_1_RBT____20130707T154252_20130707T154752_20150217T183537_0299_158_182______SVL_O_NR_001.SEN3";

    static Path[] getSlstrFiles() {
        return new Path[]{getFirstSlstrFile(), getSecondSlstrFile(), getThirdSlstrFile()};
    }

    static Path getFirstSlstrFile() {
        return getResource(TestUtils.FIRST_FILE_NAME);
    }

    static Path getSecondSlstrFile() {
        return getResource(TestUtils.SECOND_FILE_NAME);
    }

    static Path getThirdSlstrFile() {
        return getResource(TestUtils.THIRD_FILE_NAME);
    }

    private static Path getResource(String fileName) {
        final URL resource = TestUtils.class.getResource("/testing/" + fileName + "/xfdumanifest.xml");
        return UrlHelper.urlToFile(resource);
    }
}
