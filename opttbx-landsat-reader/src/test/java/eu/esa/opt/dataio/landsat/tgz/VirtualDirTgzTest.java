package eu.esa.opt.dataio.landsat.tgz;

import eu.esa.opt.dataio.VirtualDirTgz;
import eu.esa.opt.dataio.landsat.TestUtil;
import org.junit.After;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.hasItem;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class VirtualDirTgzTest {

    private VirtualDirTgz virtualDir;

    @Test
    public void testListAllTbz() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tbz/test-archive.tbz");
        virtualDir = new VirtualDirTgz(testTgz);
        String[] allFileArray = virtualDir.listAllFiles();
        assertNotNull(allFileArray);
        List<String> allFiles = Arrays.asList(allFileArray);

        assertEquals(2, allFiles.size());
        assertThat(allFiles, hasItem("dir1/file3.txt"));
        assertThat(allFiles, hasItem("file1"));
    }

    @Test
    public void testOpenTbz() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tbz/test-archive.tbz");
        virtualDir = new VirtualDirTgz(testTgz);
        assertEquals(testTgz.toString(), virtualDir.getBasePath());

        assertTrue(virtualDir.isCompressed());
        assertTrue(virtualDir.isArchive());
    }

    @Test
    public void testOpenTarBz() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tbz/test-archive.tar.bz");
        virtualDir = new VirtualDirTgz(testTgz);
        assertEquals(testTgz.toString(), virtualDir.getBasePath());

        assertTrue(virtualDir.isCompressed());
        assertTrue(virtualDir.isArchive());
    }

    @Test
    public void testOpenTarBz2() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tbz/test-archive.tar.bz2");
        virtualDir = new VirtualDirTgz(testTgz);
        assertEquals(testTgz.toString(), virtualDir.getBasePath());

        assertTrue(virtualDir.isCompressed());
        assertTrue(virtualDir.isArchive());
    }

    @Test
    public void testOpenTgz() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tgz");

        virtualDir = new VirtualDirTgz(testTgz);
        assertEquals(testTgz.toString(), virtualDir.getBasePath());

        assertTrue(virtualDir.isCompressed());
        assertTrue(virtualDir.isArchive());
    }

    @Test
    public void testOpenTar() throws IOException {
        final Path testTar = TestUtil.getTestFile("tgz/test-archive.tar");

        virtualDir = new VirtualDirTgz(testTar);
        assertEquals(testTar.toString(), virtualDir.getBasePath());

        assertFalse(virtualDir.isCompressed());
        assertTrue(virtualDir.isArchive());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testOpenNull() throws Exception {
        new VirtualDirTgz(null);
    }

    @Test
    public void testTar_getInputStream() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tar");

        virtualDir = new VirtualDirTgz(testTgz);
        assertExpectedInputStream();
    }

    @Test
    public void testTgz_getInputStream() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tgz");

        virtualDir = new VirtualDirTgz(testTgz);
        assertExpectedInputStream();
    }

    @Test(expected = IOException.class)
    public void testTar_getInputStream_invalidPath() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tar");

        virtualDir = new VirtualDirTgz(testTgz);
        virtualDir.getInputStream("test-archive/invalid_dir/no.file");
    }

    @Test(expected = IOException.class)
    public void testTgz_getInputStream_invalidPath() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tgz");

        virtualDir = new VirtualDirTgz(testTgz);
        virtualDir.getInputStream("test-archive/invalid_dir/no.file");
    }

    @Test
    public void testTar_getFile() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tar");

        virtualDir = new VirtualDirTgz(testTgz);
        assertExpectedFile("test-archive/dir1/file3.txt");
    }

    @Test
    public void testTbz_getFile() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tbz/test-archive.tar.bz2");
        virtualDir = new VirtualDirTgz(testTgz);
        assertExpectedFile("dir1/file3.txt");
    }

    @Test
    public void testTgz_getFile() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tgz");

        virtualDir = new VirtualDirTgz(testTgz);
        assertExpectedFile("test-archive/dir1/file3.txt");
    }

    @Test
    public void testTar_noDirInTar_getFile() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive_wo_dir.tar");

        virtualDir = new VirtualDirTgz(testTgz);
        final Path file_1 = virtualDir.getFile("file1.txt");
        assertNotNull(file_1);
    }

    @Test(expected = IOException.class)
    public void testTar_getFile_invalidPath() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tar");

        virtualDir = new VirtualDirTgz(testTgz);
        virtualDir.getFile("test-archive/invalid_dir/missing.file");
    }

    @Test(expected = IOException.class)
    public void testTgz_getFile_invalidPath() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tgz");

        virtualDir = new VirtualDirTgz(testTgz);
        virtualDir.getFile("test-archive/invalid_dir/missing.file");
    }

    @Test
    public void testTar_list() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tar");

        virtualDir = new VirtualDirTgz(testTgz);
        assertCorrectList();
    }

    @Test
    public void testTgz_list() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tgz");

        virtualDir = new VirtualDirTgz(testTgz);
        assertCorrectList();
    }

    @Test(expected = IOException.class)
    public void testTar_list_invalidPath() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tar");

        virtualDir = new VirtualDirTgz(testTgz);
        virtualDir.list("in/valid/path");
    }

    @Test(expected = IOException.class)
    public void testTgz_list_invalidPath() throws IOException {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tgz");

        virtualDir = new VirtualDirTgz(testTgz);
        virtualDir.list("in/valid/path");
    }

    @Test
    public void testFinalize() throws Throwable {
        final Path testTgz = TestUtil.getTestFile("tgz/test-archive.tgz");

        virtualDir = new VirtualDirTgz(testTgz);
        assertExpectedFile("test-archive/dir1/file3.txt");

        final Path tempDir = virtualDir.getTempDir();
        assertNotNull(tempDir);

        assertTrue(Files.isDirectory(tempDir));

        virtualDir.close();
        assertFalse(Files.isDirectory(tempDir));
    }

    @Test
    public void testGetFilenameFromPath_Windows() {
        final String fullPath = "C:\\bla\\blubber\\theFile.txt";
        assertEquals("theFile.txt", VirtualDirTgz.getFilenameFromPath(fullPath));

        final String relativePath = "bla\\schnuffi\\schnatter.txt";
        assertEquals("schnatter.txt", VirtualDirTgz.getFilenameFromPath(relativePath));
    }

    @Test
    public void testGetFilenameFromPath_Linux() {
        final String fullPath = "/bla/blubber/theFile.txt";
        assertEquals("theFile.txt", VirtualDirTgz.getFilenameFromPath(fullPath));

        final String relativePath = "bla/schnuffi/schnatter.txt";
        assertEquals("schnatter.txt", VirtualDirTgz.getFilenameFromPath(relativePath));
    }

    @Test
    public void testGetFilenameFromPath_notAPath() {
        final String file = "theFile.txt";
        assertEquals(file, VirtualDirTgz.getFilenameFromPath(file));
    }

    @Test
    public void testIsTgz() {
        assertTrue(VirtualDirTgz.isTgz("test_archive.tar.gz"));
        assertTrue(VirtualDirTgz.isTgz("test_archive.tgz"));

        assertFalse(VirtualDirTgz.isTgz("test_archive.tar"));
        assertFalse(VirtualDirTgz.isTgz("test_archive.exe"));
        assertFalse(VirtualDirTgz.isTgz("test_archive"));
    }

    @After
    public void tearDown() {
        if (virtualDir != null) {
            virtualDir.close();
        }
    }

    private void assertExpectedInputStream() throws IOException {
        final InputStream inputStream = virtualDir.getInputStream("test-archive/file2.txt");
        try {
            assertNotNull(inputStream);

            final byte[] buffer = new byte[512];
            int bytesRead = inputStream.read(buffer);
            assertEquals(9, bytesRead);
            assertEquals("content2", new String(buffer).trim());
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }

    private void assertExpectedFile(String filePath) throws IOException {
        final Path file = virtualDir.getFile(filePath);
        assertNotNull(file);
        assertTrue((Files.isRegularFile(file)));

        try (InputStream inputStream = Files.newInputStream(file)) {
            final byte[] buffer = new byte[512];
            int bytesRead = inputStream.read(buffer);
            assertEquals(9, bytesRead);
            assertEquals("content3", new String(buffer).trim());
        }
    }

    private void assertCorrectList() throws IOException {
        String[] list = virtualDir.list("");
        List<String> dirList = Arrays.asList(list);
        assertEquals(1, dirList.size());
        assertTrue(dirList.contains("test-archive"));

        list = virtualDir.list("test-archive");
        dirList = Arrays.asList(list);
        assertEquals(3, dirList.size());
        assertTrue(dirList.contains("dir1"));
        assertTrue(dirList.contains("file1.txt"));
        assertTrue(dirList.contains("file2.txt"));

        list = virtualDir.list("test-archive/dir1");
        dirList = Arrays.asList(list);
        assertEquals(1, dirList.size());
        assertTrue(dirList.contains("file3.txt"));
    }

}
