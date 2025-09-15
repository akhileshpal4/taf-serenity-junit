package com.akhilesh.test.utils.controllers;

import com.akhilesh.test.dataobjects.api.ApiTestContext;
import com.akhilesh.test.dataobjects.common.BaseTestContext;
import com.akhilesh.test.dataobjects.common.ReplaceableContext;
import com.akhilesh.test.dataobjects.ui.UiTestContext;
import com.akhilesh.test.testcases.common.TestDataAcceptor;
import com.akhilesh.test.utils.AppEnvironmentUtils;
import com.akhilesh.test.utils.SerializationUtils;
import com.akhilesh.test.utils.StringUtilities;
import com.akhilesh.test.utils.constants.AppEnvironment;
import com.akhilesh.test.utils.io.DataFilePathBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

import static com.akhilesh.test.dataobjects.common.BaseTestContext.STUB;

@Slf4j
public class DataProvider {

    public static final String TEST_DATA_ROOT = "testdata";

    public static <TContext extends BaseTestContext> Stream<TContext> readContextData(Class<TContext> contextType, Map<String, String> replacementToken, String... fileNames) {
        if (fileNames == null || fileNames.length == 0) {
            return Stream.empty();
        }
        return Arrays.stream(fileNames).filter(StringUtils::isNotBlank)
                .flatMap(fileName -> readContextDataFromFile(contextType, replacementToken, fileName));
    }

    public static <T extends TestDataAcceptor> String resolveTestDataFilePath(Class<T> testClassType, String testDataFileName, String testDataNameSuffix) {
        final String REGEX_SEARCH = ".*\\.(api|ui)(\\..*\\w+)", REPLACEMENT = "$1$2";
        final AppEnvironment CURR_ENV = AppEnvironmentUtils.getEnvironment().orElse(AppEnvironment.UNDEFINED);

        String relativeFilePath = (StringUtils.isBlank(testDataFileName)
                ? testClassType.getName()
                : testClassType.getPackageName() + File.separator + testDataFileName)
                .replaceAll(REGEX_SEARCH, REPLACEMENT)
                .replace(".",File.separator)+
                (StringUtils.isBlank(testDataNameSuffix)?StringUtils.EMPTY:testDataNameSuffix);

        return DataFilePathBuilder.builder().root(TEST_DATA_ROOT)
                .environment(CURR_ENV).fileName(relativeFilePath)
                .fileExtension("json").build().toString();
    }

    public static <T extends TestDataAcceptor> String resolveTestDataFilePath(Class<T> testClassType, String testDataNameSuffix) {
        return DataProvider.resolveTestDataFilePath(testClassType,null,testDataNameSuffix);
    }

    public static <T> List<T> readListFromFile(String filePath, Class<T> object) {
        String content = getRawDataFileContent(filePath);

        return SerializationUtils.deserializeToListOrFail(content, object);
    }

    private static String getRawDataFileContent(String filePath) {
        final URL resource = DataProvider.class.getClassLoader().getResource(filePath);
        String result = StringUtils.EMPTY;

        if (resource == null) {
            log.error("cannot find test data `{}`", filePath);
            result = SerializationUtils.serializeToString(List.of(STUB));
            return result;
        }

        try {
            result = Files.readString(Path.of(resource.toURI()));
        } catch (Exception e) {
            log.error("Error reading data from {}:{}", filePath, e.toString());
        }
        return result;
    }

    private static <TContext extends BaseTestContext> Stream<TContext> readContextDataFromFile(Class<TContext> contextType, Map<String, String> replacementToken, String fileName) {
        List<String> rawList = new ArrayList<>(
                Optional.ofNullable(readListFromFile(fileName, Map.class)).orElse(Collections.emptyList()).stream()
                        .map(SerializationUtils::serializeToString).toList()
        );

        if (rawList.isEmpty()) {
            return Stream.empty();
        }

        Map<String, String> dynamicToken = Optional.ofNullable(replacementToken).orElseGet(HashMap::new);

        rawList.replaceAll(item -> {
            ReplaceableContext ctx = SerializationUtils.deserializeToType(item, ReplaceableContext.class);
            if (ctx == null) {
                return item;
            }

            Map<String, String> replMap = new HashMap<>(dynamicToken);
            Optional.ofNullable(ctx.getTokenDefinition()).ifPresent(replMap::putAll);
            return StringUtilities.resolveToken(item, replMap);
        });

        return rawList.stream().map(e -> SerializationUtils.deserializeToType(e, contextType)).filter(Objects::nonNull);
    }

    public static void main(String[] args) {
        // var s=DataProvider.readListFromFile("testdata/uat/validUser.json", Map.class);
        //var s=DataProvider.readListFromFile("testdata/dev/newUser.json", Map.class);
        //System.out.println("akhilesh:"+s);

        var v = readContextData(ApiTestContext.class, Map.of("JOB", "Software"), "testdata/dev/newUser.json", "testdata/dev/newUser1.json");
        //System.out.println(v.toList());


        System.out.println(ApiTestContext.class.getName());
        System.out.println(UiTestContext.class.getName());
        String REGEX_SEARCH = ".*\\.(api|ui)(\\..*\\w+)";
        String REPLACEMENT = "$1$2";
        System.out.println(ApiTestContext.class.getName().replaceAll(REGEX_SEARCH, REPLACEMENT));
        System.out.println(UiTestContext.class.getName().replaceAll(REGEX_SEARCH, REPLACEMENT));

    }
}
