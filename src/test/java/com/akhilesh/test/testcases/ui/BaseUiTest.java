package com.akhilesh.test.testcases.ui;

import com.akhilesh.test.dataobjects.ui.UiTestContext;
import com.akhilesh.test.extensions.TagProcessingExtension;
import com.akhilesh.test.extensions.TaggedTestExecutionHandler;
import com.akhilesh.test.testcases.common.TestDataAcceptor;
import com.akhilesh.test.utils.controllers.DataProvider;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

@Slf4j
@ExtendWith(SerenityJUnit5Extension.class)
@ExtendWith(TaggedTestExecutionHandler.class)
@ExtendWith(TagProcessingExtension.class)
public class BaseUiTest implements TestDataAcceptor {
    protected static final String TEST_DATA_SOURCE = "testDataSource";
    @Override
    public String resolveTestDataFileName() {
        return DataProvider.resolveTestDataFilePath(this.getClass(), StringUtils.EMPTY);
    }

    @Override
    public String resolveTestDataFileName(String fileSuffix) {
        return DataProvider.resolveTestDataFilePath(this.getClass(),fileSuffix);
    }

    protected Stream<Arguments> loadTestData(){
        return this.loadTestData(UiTestContext.class,this.resolveTestDataFileName());
    }

    protected Stream<Arguments> loadTestData(String fileSuffix){
        return this.loadTestData(UiTestContext.class,this.resolveTestDataFileName(fileSuffix));
    }

    protected <TContext extends UiTestContext> Stream<Arguments> loadTestData(Class<TContext> type,String ...fileNames){
        return DataProvider.readContextData(type,this.getReplacementTokensMap(),fileNames)
                .map(ctx->Arguments.arguments(Named.named(ctx.getName(),ctx)));
    }
}
