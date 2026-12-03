package gov.nasa.gsfc.seadas.dataio;

import com.bc.ceres.annotation.STTM;
import com.bc.ceres.core.runtime.internal.IOHelper;
import org.esa.snap.core.dataio.DecodeQualification;
import org.esa.snap.runtime.EngineConfig;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SeadasHelperTest {

    @Test
    @STTM("SNAP-3882")
    public void testCheckInputObject_fileInput() {
        DecodeQualification decodeQualification = SeadasHelper.checkInputObject(Path.of("out/of/reality/and/not/there"));
        assertEquals(DecodeQualification.UNABLE, decodeQualification);

        final Path tempFile = IOHelper.createTempFile("whatever", "dont_care");
        decodeQualification = SeadasHelper.checkInputObject(tempFile);
        assertEquals(DecodeQualification.SUITABLE, decodeQualification);
    }

    @Test
    @STTM("SNAP-3882")
    public void testCheckInputObject_directoryInput() {
        final Path directory = EngineConfig.instance().userDir();
        assertTrue(Files.isDirectory(directory));

        final DecodeQualification decodeQualification = SeadasHelper.checkInputObject(directory);
        assertEquals(DecodeQualification.UNABLE, decodeQualification);
    }

}
