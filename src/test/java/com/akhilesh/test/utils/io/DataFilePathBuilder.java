package com.akhilesh.test.utils.io;

import com.akhilesh.test.utils.constants.AppEnvironment;
import lombok.Builder;
import org.apache.commons.lang3.StringUtils;

import java.nio.file.Path;

@Builder
public class DataFilePathBuilder {
    private String root;
    private AppEnvironment environment;
    private String fileName;
    private String fileExtension;

    @Override
    public String toString() {
        return Path.of(this.root, this.environment.isDefined() ? this.environment.name().toLowerCase() : "all", this.fileName)
                + (StringUtils.isBlank(this.fileExtension) ? StringUtils.EMPTY : ".%s".formatted(this.fileExtension));
    }
}
