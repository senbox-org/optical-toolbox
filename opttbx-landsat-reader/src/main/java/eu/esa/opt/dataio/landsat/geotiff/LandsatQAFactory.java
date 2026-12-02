package eu.esa.opt.dataio.landsat.geotiff;

import eu.esa.opt.dataio.landsat.geotiff.c1.CollectionMSSLandsatQA;
import eu.esa.opt.dataio.landsat.geotiff.c1.CollectionOLILandsatQA;
import eu.esa.opt.dataio.landsat.geotiff.c1.CollectionTMLandsatQA;
import eu.esa.opt.dataio.landsat.geotiff.c2.Collection2MSSLandsatQA;
import eu.esa.opt.dataio.landsat.geotiff.c2.Collection2OLILandsatQA;
import eu.esa.opt.dataio.landsat.geotiff.c2.Collection2TMLandsatQA;

import java.io.BufferedReader;
import java.nio.file.Path;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Created by obarrile on 02/01/2019.
 */
public class LandsatQAFactory {

    static LandsatQA create(Path mtlFile) throws IOException {
        boolean isOLI = false;
        boolean isMSS = false;
        boolean isTM = false;

        BufferedReader reader = null;
        int collection = LandsatTypeInfo.getCollectionNumber(mtlFile.getFileName().toString());
        boolean isCollectionProduct = collection > 0;
        try {
            reader = Files.newBufferedReader(mtlFile);
            String line = reader.readLine();
            while (line != null) {
                if (line.contains("SENSOR_ID")) {
                    if (line.contains("OLI")) {
                        isOLI = true;
                    } else if (line.contains("MSS")) {
                        isMSS = true;
                    } else if (line.contains("TM")) {
                        isTM = true;
                    }
                }
                if (isCollectionProduct && isMSS)
                    return collection == 1 ? new CollectionMSSLandsatQA() : new Collection2MSSLandsatQA();
                if (isCollectionProduct && isOLI)
                    return collection == 1 ? new CollectionOLILandsatQA() : new Collection2OLILandsatQA();
                if (isCollectionProduct && isTM)
                    return collection == 1 ? new CollectionTMLandsatQA() : new Collection2TMLandsatQA();
                if (!isCollectionProduct && isOLI) return new PreCollectionLandsatQA();

                line = reader.readLine();
            }
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
        return null;
    }
}
