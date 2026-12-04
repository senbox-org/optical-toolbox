package eu.esa.opt.dataio.s3.meris;

import com.bc.ceres.core.VirtualDir;
import eu.esa.opt.dataio.s3.Sentinel3ProductReader;
import org.esa.snap.core.datamodel.Product;

import java.nio.file.Path;
import java.io.IOException;

/**
 * @author Tonio Fincke
 */
public class MerisLevel1ProductReader extends Sentinel3ProductReader {

    public MerisLevel1ProductReader(MerisLevel1ProductPlugIn readerPlugIn) {
        super(readerPlugIn);
    }

    @Override
    protected Product readProductNodesImpl() throws IOException {
        final Path inputFile = getInputFile();
        ensureVirtualDir(inputFile);
        final VirtualDir virtualDir = getVirtualDir();

        final Path baseFile = virtualDir.getBaseFile();
        String baseFileName = baseFile.getFileName().toString();
        final MerisLevel1ProductPlugIn readerPlugIn = (MerisLevel1ProductPlugIn) getReaderPlugIn();
        final String sourcePattern = readerPlugIn.getSourcePattern();
        if (baseFileName.matches(sourcePattern)) {
            setFactory(new MerisLevel1ProductFactory(this));
        }
        return createProduct();
    }
}
