package com.akhilesh.test.utils.io;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Slf4j
@UtilityClass
public class FileSystemUtils {

    public static void deleteFile(String filePath) {

        try {
            Files.delete(Paths.get(filePath));
        } catch (IOException e) {
            log.warn(e.getMessage());
        }
    }

    public static Path getDownloadDirectory() {
        return Path.of(System.getProperty("user.home"), "Downloads");
    }
}
