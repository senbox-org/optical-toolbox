package eu.esa.opt.dataio.s3.synergy;

import eu.esa.opt.dataio.s3.util.S3NetcdfReader;

import java.nio.file.Path;

/**
 * @author Tonio Fincke
 */
public class SynNetcdfReaderFactory {

    public static S3NetcdfReader createSynNetcdfReader(Path file) {
        final String fileName = file.getFileName().toString();
        if(fileName.startsWith("OLC_RADIANCE_") || fileName.startsWith("MISREGIST") ||
                fileName.startsWith("SLST_NAD") || fileName.equals("GEOLOCATION_REF.nc")) {
            return new SynOlcRadReader();
        } else {
            return new S3NetcdfReader();
        }
    }

}
