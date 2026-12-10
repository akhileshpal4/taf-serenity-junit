package com.akhilesh.test.unittest.utils.io;

import com.akhilesh.test.utils.constants.AppEnvironment;
import com.akhilesh.test.utils.io.DataFilePathBuilder;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class DataFilePathBuilderTest {

    @Test
    void buildsPathForNamedEnvironment() {
        String path = DataFilePathBuilder.builder()
                .root("testdata")
                .environment(AppEnvironment.PREPROD)
                .fileName("api/pets")
                .fileExtension("json")
                .build()
                .toString();

        assertThat(Path.of(path)).isEqualTo(Path.of("testdata", "preprod", "api/pets.json"));
    }

    @Test
    void usesAllForUndefinedEnvironment() {
        String path = DataFilePathBuilder.builder()
                .root("testdata")
                .environment(AppEnvironment.UNDEFINED)
                .fileName("sample")
                .fileExtension("json")
                .build()
                .toString();

        assertThat(Path.of(path)).isEqualTo(Path.of("testdata", "all", "sample.json"));
    }
}
