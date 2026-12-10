package com.akhilesh.test.utils.io;

import lombok.experimental.UtilityClass;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static com.akhilesh.test.testcases.ui.BaseUiTest.logger;

@UtilityClass
public class FileSystemUtils {

    public static void deleteFile(String filePath) {

        try {
            Files.delete(Paths.get(filePath));
        } catch (IOException e) {
            logger.warn(e.getMessage());
        }
    }

    public static Path getDownloadDirectory() {
        return Path.of(System.getProperty("user.home"), "Downloads");
    }
}
