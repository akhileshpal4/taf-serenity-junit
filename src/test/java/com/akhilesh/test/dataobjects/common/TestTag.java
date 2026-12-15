package com.akhilesh.test.dataobjects.common;

import com.akhilesh.test.common.constants.TestStatusTag;
import com.akhilesh.test.common.constants.TestTagCategory;
import com.akhilesh.test.testcases.common.constants.TestCategory;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;


public final class TestTag {
    public static final String TAG_DELIMITER = ",";
    public static final String TAG_PARTS_DELIMITER = ":";
    public static final String TAG_ATTRIBUTE_DELIMITER_OUT = "|";
    private static final String TAG_ATTRIBUTE_DELIMITER = "\\%s".formatted(TAG_ATTRIBUTE_DELIMITER_OUT);

    private static final String[] KNOWN_BLACK_TAG = {TestStatusTag.IGNORE.getTagName(), TestStatusTag.UNDEFINED.getTagName()};
    private static final String[] KNOWN_GRAY_TAG = {TestStatusTag.BLOCKED.getTagName(), TestStatusTag.OUTDATED.getTagName(), TestStatusTag.DISABLED.getTagName(), TestCategory.LOCAL_LAUNCH};

    @Getter
    private TestTagCategory category;

    @Getter
    private String tagName;

    @Getter
    private List<String> attributes;

    private TestTag(String tagDefinition) {
        this.category = TestTagCategory.UNDEFINED;
        this.tagName = StringUtils.EMPTY;
        this.attributes = Collections.emptyList();

        if (StringUtils.isBlank(tagDefinition)) {
            return;
        }

        final String[] tagPart = tagDefinition.trim().split(TAG_PARTS_DELIMITER);

        this.tagName = tagPart[0];
        this.category = Arrays.stream(KNOWN_BLACK_TAG).anyMatch(bt -> bt.equalsIgnoreCase(this.tagName))
                ? TestTagCategory.BLACK
                : Arrays.stream(KNOWN_GRAY_TAG).anyMatch(gt -> gt.equalsIgnoreCase(this.tagName))
                ? TestTagCategory.GREY
                : TestTagCategory.WHITE;

        if (tagPart.length > 1 && StringUtils.isNotBlank(tagPart[1])) {

            this.attributes =
                    Arrays.stream(tagPart[1].trim().split(TAG_ATTRIBUTE_DELIMITER)).filter(StringUtils::isNotBlank)
                            .map(String::trim).collect(Collectors.toMap(String::toLowerCase,
                                    attr -> attr,
                                    (existing, replacement) -> existing,
                                    LinkedHashMap::new))
                            .values().stream().toList();
        }
    }

    public static List<TestTag> initFrom(String tagDefinition) {
        if (StringUtils.isBlank(tagDefinition)) {
            return Collections.emptyList();
        }

        Collection<TestTag> testTags =
                Arrays.stream(tagDefinition.trim().split(TAG_DELIMITER)).filter(StringUtils::isNotBlank)
                        .map(TestTag::new).collect(Collectors.toMap(tag -> tag.getTagName().toLowerCase(),
                                tag -> tag,
                                (existing, replacement) -> existing,
                                LinkedHashMap::new)).values();

        return testTags.stream().toList();
    }

    public static String toString(List<TestTag> tags) {
        return CollectionUtils.isEmpty(tags)
                ? StringUtils.EMPTY
                : tags.stream().map(TestTag::toString).collect(Collectors.joining(TAG_DELIMITER));
    }

    @Override
    public int hashCode() {
        return this.tagName.toUpperCase().hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        if (this == obj) {
            return true;
        }
        return StringUtils.equalsIgnoreCase(this.tagName, ((TestTag) obj).tagName);
    }

    @Override
    public String toString() {
        return CollectionUtils.isEmpty(this.attributes)
                ? this.tagName
                : "%s%s%s".formatted(this.tagName, TAG_PARTS_DELIMITER,
                String.join(TAG_ATTRIBUTE_DELIMITER_OUT, this.attributes));
    }


    public static void main(String[] args) {
        String s = "Priority-1,Blocked:DOXIA-1001|DOXIA-1002,Disabled:DOXIA-1003,smoke";
        System.out.println(initFrom(s));
    }
}
