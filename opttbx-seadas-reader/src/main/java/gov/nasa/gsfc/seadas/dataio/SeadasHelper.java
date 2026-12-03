package gov.nasa.gsfc.seadas.dataio;

import org.esa.snap.core.dataio.DecodeQualification;

import java.nio.file.Files;
import java.nio.file.Path;

public class SeadasHelper {

    // Set to "true" to output debugging information.
    // Don't forget to set back to "false" in production code!
    //
    private static final boolean DEBUG = false;

    static DecodeQualification checkInputObject(Path inputFile) {
        if (inputFile == null) {
            return DecodeQualification.UNABLE;
        }
        if (!Files.isRegularFile(inputFile)) {
            if (DEBUG) {
                System.out.println("# Not a file: " + inputFile);
            }
            return DecodeQualification.UNABLE;
        }

        return DecodeQualification.SUITABLE;
    }

}
