package com.akhilesh.test.dataobjects.common;

import com.akhilesh.test.common.constants.TestStatusTag;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.htmlunit.util.StringUtils;

import java.util.regex.Pattern;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseTestContext {
    protected String name;
    protected String tag;

    public static final BaseTestContext STUB = BaseTestContext.builder().name("Dummy Test")
            .tag("%s%s%s".formatted(TestStatusTag.IGNORE.name(), TestTag.TAG_PARTS_DELIMITER
                    , "No Test data file present")).build();

    public boolean containsAnyTag(String tagToSearch) {
        if (StringUtils.isBlank(tagToSearch) || StringUtils.isBlank(this.tag)) {
            return false;
        }
        return Pattern.compile(Pattern.quote(tagToSearch), Pattern.CASE_INSENSITIVE).matcher(this.tag).find();
    }

    @Override
    public String toString() {
        return "%s [%s]".formatted(this.name, this.tag);
    }
}
