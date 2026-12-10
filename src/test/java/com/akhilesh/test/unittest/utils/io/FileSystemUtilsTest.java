package com.akhilesh.test.unittest.utils.io;

import com.akhilesh.test.utils.io.FileSystemUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class FileSystemUtilsTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void deletesExistingFile() throws IOException {
        Path file = Files.createFile(temporaryDirectory.resolve("remove-me.txt"));

        FileSystemUtils.deleteFile(file.toString());

        assertThat(file).doesNotExist();
    }

    @Test
    void ignoresMissingFileAndFindsUserDownloadDirectory() {
        FileSystemUtils.deleteFile(temporaryDirectory.resolve("missing.txt").toString());

        assertThat(FileSystemUtils.getDownloadDirectory())
                .isEqualTo(Path.of(System.getProperty("user.home"), "Downloads"));
    }
}
