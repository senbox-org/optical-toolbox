package eu.esa.opt.slstr.pdu.stitching.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * @author Tonio Fincke
 */
class SlstrL1bFileNameValidator {

    private static final Pattern DIRECTORY_NAME_PATTERN = Pattern.compile("S3.?_SL_1_RBT_.*(.SEN3)?");

    static boolean isValidSlstrL1BFile(Path f) {
        return (f.getFileName().toString().equals("xfdumanifest.xml") && isValidDirectoryName(f.getParent().getFileName().toString()) || Files.isDirectory(f));
    }

    static boolean isValidDirectoryName(String name) {
        return DIRECTORY_NAME_PATTERN.matcher(name).matches();
    }

}
