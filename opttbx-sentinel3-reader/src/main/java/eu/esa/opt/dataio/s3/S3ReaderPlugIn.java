package eu.esa.opt.dataio.s3;

import org.esa.snap.core.dataio.ProductReaderPlugIn;

import java.nio.file.Path;

abstract public class S3ReaderPlugIn implements ProductReaderPlugIn {

    protected static final Class[] SUPPORTED_INPUT_TYPES = {String.class, Path.class};
    protected static final String MANIFEST_BASE = "xfdumanifest";
    protected static final String ALTERNATIVE_MANIFEST_BASE = "L1c_Manifest";

    @Override
    public Class[] getInputTypes() {
        return SUPPORTED_INPUT_TYPES;
    }

    protected static boolean isDirectory(String extension) {
        return !(".zip".equalsIgnoreCase(extension) || ".xml".equalsIgnoreCase(extension));
    }
}
