package com.akhilesh.test.unittest.utils.controllers;

import com.akhilesh.test.common.constants.TestStatusTag;
import com.akhilesh.test.extensions.exception.DetailedTestAbortException;
import com.akhilesh.test.utils.constants.ConfigurationKeys;
import com.akhilesh.test.utils.controllers.TagProcessor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TagProcessorTest {

    private String previousDataTags;

    @AfterEach
    void restoreDataTags() {
        if (previousDataTags == null) {
            System.clearProperty(ConfigurationKeys.DATA_TAGS);
        } else {
            System.setProperty(ConfigurationKeys.DATA_TAGS, previousDataTags);
        }
    }

    @Test
    void allowsRunnableTagsAndMatchingRequestedTags() {
        previousDataTags = System.getProperty(ConfigurationKeys.DATA_TAGS);
        System.clearProperty(ConfigurationKeys.DATA_TAGS);
        assertThatCode(() -> TagProcessor.assumeTestRunnable("Priority-1")).doesNotThrowAnyException();

        System.setProperty(ConfigurationKeys.DATA_TAGS, "smoke");
        assertThatCode(() -> TagProcessor.assumeTestRunnable("smoke,Priority-1")).doesNotThrowAnyException();
    }

    @Test
    void abortsBlackTagsAndUnrequestedGrayTags() {
        previousDataTags = System.getProperty(ConfigurationKeys.DATA_TAGS);
        System.clearProperty(ConfigurationKeys.DATA_TAGS);

        assertThatThrownBy(() -> TagProcessor.assumeTestRunnable("Ignore:reason"))
                .isInstanceOf(DetailedTestAbortException.class)
                .satisfies(exception -> assertThat(((DetailedTestAbortException) exception).getReason())
                        .isEqualTo(TestStatusTag.IGNORE));
        assertThatThrownBy(() -> TagProcessor.assumeTestRunnable("Blocked:ticket"))
                .isInstanceOf(DetailedTestAbortException.class)
                .satisfies(exception -> assertThat(((DetailedTestAbortException) exception).getReason())
                        .isEqualTo(TestStatusTag.BLOCKED));
    }

    @Test
    void abortsWhenRequestedTagDoesNotMatch() {
        previousDataTags = System.getProperty(ConfigurationKeys.DATA_TAGS);
        System.setProperty(ConfigurationKeys.DATA_TAGS, "smoke");

        assertThatThrownBy(() -> TagProcessor.assumeTestRunnable("regression"))
                .isInstanceOf(DetailedTestAbortException.class)
                .satisfies(exception -> assertThat(((DetailedTestAbortException) exception).getReason())
                        .isEqualTo(TestStatusTag.NO_MATCH));
    }
}
