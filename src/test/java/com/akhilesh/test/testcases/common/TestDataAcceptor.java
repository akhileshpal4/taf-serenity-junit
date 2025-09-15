package com.akhilesh.test.testcases.common;

import java.util.Collections;
import java.util.Map;

public interface TestDataAcceptor {

    String resolveTestDataFileName();

    String resolveTestDataFileName(String fileSuffix);

    default Map<String,String> getReplacementTokensMap(){
        return Collections.emptyMap();
    }
}
