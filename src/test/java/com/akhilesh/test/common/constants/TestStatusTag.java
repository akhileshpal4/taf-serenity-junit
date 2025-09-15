package com.akhilesh.test.common.constants;


import lombok.Getter;

@Getter
public enum TestStatusTag {
    BLOCKED("Blocked", "Test case is blocked due to dependencies or external issues"),
    OUTDATED("Outdated", "Test case is outdated and needs to be updated"),
    DISABLED("Disabled", "Test case is temporarily disabled"),
    NO_MATCH("NoMatch", "No match with input tag"),
    SKIPPED("Skipped", "Not eligible for launching in current setup"),
    IGNORE("Ignore", "Intentionally ignored"),
    UNDEFINED("Undefined", "No specific resion defined");

    private final String tagName;
    private final String description;
    TestStatusTag(String tagName,String description){
        this.tagName=tagName;
        this.description=description;
    }

}
