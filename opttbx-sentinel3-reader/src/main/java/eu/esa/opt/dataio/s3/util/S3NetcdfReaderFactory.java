package eu.esa.opt.dataio.s3.util;

import java.nio.file.Path;

/**
 * @author Tonio Fincke
 */
public class S3NetcdfReaderFactory {

    public static S3NetcdfReader createS3NetcdfProduct(Path file) {
        final String fileName = file.getFileName().toString();
        if (fileName.equals("tie_meteo.nc")) {
            return new TieMeteoReader();
        } else if (fileName.equals("instrument_data.nc")) {
            return new InstrumentDataReader();
        } else {
            return new S3NetcdfReader();
        }
    }

}
