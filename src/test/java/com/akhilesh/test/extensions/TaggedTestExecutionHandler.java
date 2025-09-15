package com.akhilesh.test.extensions;

import com.akhilesh.test.common.constants.TestStatusTag;
import com.akhilesh.test.dataobjects.common.TestTag;
import com.akhilesh.test.extensions.exception.DetailedTestAbortException;
import net.thucydides.core.steps.StepEventBus;
import net.thucydides.model.domain.ReportData;
import net.thucydides.model.domain.TestOutcome;
import net.thucydides.model.domain.TestResult;
import net.thucydides.model.domain.TestStep;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.opentest4j.TestAbortedException;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TaggedTestExecutionHandler implements TestExecutionExceptionHandler {

    private static final Map<TestStatusTag, TestResult> ABORTION_RESULT_MAP=
            Map.of(TestStatusTag.BLOCKED,TestResult.SKIPPED,
                    TestStatusTag.OUTDATED,TestResult.SKIPPED,
                    TestStatusTag.DISABLED,TestResult.SKIPPED,
                    TestStatusTag.NO_MATCH,TestResult.IGNORED,
                    TestStatusTag.UNDEFINED,TestResult.IGNORED);
    @Override
    public void handleTestExecutionException(ExtensionContext extensionContext, Throwable throwable) throws Throwable {

        if(!(throwable instanceof TestAbortedException)){
            throw  throwable;
        }

        final TestOutcome outcome= StepEventBus.getEventBus().getBaseStepListener().getCurrentTestOutcome();

        if(outcome!=null){

            List<TestTag> testTags= Collections.emptyList();
            TestResult result=TestResult.IGNORED;

            final DetailedTestAbortException  exception= (throwable instanceof DetailedTestAbortException)
                    ?(DetailedTestAbortException)throwable:null;

            if(exception!=null){
                testTags=exception.getTestTags();
                result=ABORTION_RESULT_MAP.getOrDefault(exception.getReason(),TestResult.IGNORED);
            }

            final String DELIMITER="\n-";
            final String description="%s%s".formatted(throwable.getMessage(),
                   testTags.stream().map(t->"[%s]->{%s}".formatted(t.getTagName().toLowerCase(),t.toString()))
                           .collect(Collectors.joining(DELIMITER,DELIMITER, StringUtils.EMPTY)));

            publishTestStep(outcome,result,description);

        }

        throw throwable;
    }

    private static void publishTestStep(TestOutcome outcome,TestResult result,String description){
        TestStep step=new TestStep("Initialization of test execution").withResult(result);

        step.recordReportData(
                ReportData.withTitle("Test was %s. See the details".formatted(result))
                        .andContents(description));

        outcome.getTestSteps().clear();
        outcome.withResult(result).recordStep(step);
    }
}
