package com.akhilesh.test.extensions.exception;

import com.akhilesh.test.common.constants.TestStatusTag;
import com.akhilesh.test.dataobjects.common.TestTag;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.opentest4j.TestAbortedException;

import java.util.Collections;
import java.util.List;

public class DetailedTestAbortException extends TestAbortedException {

    @Getter
    private TestStatusTag reason;

    @Getter
    private List<TestTag> testTags;

    public DetailedTestAbortException(TestStatusTag reason,List<TestTag> testTags) {
        super(reason.getDescription());
        this.reason=reason;
        this.testTags= CollectionUtils.isEmpty(testTags)? Collections.emptyList():testTags;
    }
}
