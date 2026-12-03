package eu.esa.opt.dataio.probav;

import hdf.hdf5lib.H5;
import hdf.hdf5lib.HDF5Constants;
import hdf.object.FileFormat;

import java.nio.file.Path;

/**
 * ProbaV Product File class
 *
 * @author adraghici
 */
public class ProbaVFile implements AutoCloseable {

    /**
     * the HDF5 object
     */
    private final FileFormat h5File;

    /**
     * Creates a new instance of this class
     * @param inputFile the ProbaV file path object
     */
    public ProbaVFile(Path inputFile) {
        try {
            final FileFormat h5FileFormat = FileFormat.getFileFormat(FileFormat.FILE_TYPE_HDF5);
            this.h5File = h5FileFormat.createInstance(inputFile.toAbsolutePath().toString(), FileFormat.READ);
        } catch (Exception e) {
            throw new IllegalStateException("Error initialising ProbaV product '" + this.getFileName() + "': " + e.getMessage());
        }
    }

    /**
     * Gets the HDF5 object of ProbaV file
     * @return the HDF5 object of ProbaV file
     */
    public FileFormat getH5File() {
        open();
        return h5File;
    }

    public long getFileId() throws Exception {
        return H5.H5Fopen(h5File.getAbsolutePath(),   // Name of the file to access.
                HDF5Constants.H5F_ACC_RDONLY,  // File access flag
                HDF5Constants.H5P_DEFAULT);
    }

    /**
     * Gets the file name of ProbaV file
     * @return the file name of ProbaV file
     */
    public String getFileName() {
        return this.h5File.getAbsoluteFile().toPath().getFileName().toString();
    }

    /**
     * Gets the file path of ProbaV file
     * @return the file path of ProbaV file
     */
    public Path getFileLocation() {
        return this.h5File.getAbsoluteFile().toPath();
    }

    /**
     * Opens the HDF5 object of ProbaV file
     */
    private void open() {
        try {
            if (this.h5File != null) {
                this.h5File.open();
            }
        } catch (Exception e) {
            throw new IllegalStateException("Error opening ProbaV product '" + this.getFileName() + "': " + e.getMessage());
        }
    }

    /**
     * Closes the HDF5 object of ProbaV file
     * @throws Exception if an error occurs
     */
    @Override
    public void close() throws Exception {
        if (this.h5File != null) {
            this.h5File.close();
        }
    }
}
