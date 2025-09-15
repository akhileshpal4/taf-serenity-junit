package com.akhilesh.test.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

@UtilityClass
public class StringUtilities {

    public static String resolveToken(String input, Map<String,String> tokenMap){
        if(StringUtils.isBlank(input)||tokenMap==null||tokenMap.isEmpty()){
            return StringUtils.defaultString(input);
        }
        String result=input;
        for(var entry:tokenMap.entrySet()){
            String regex="\\$\\{%s\\}".formatted(entry.getKey());
            result=result.replaceAll(regex,entry.getValue());
        }
        return result;
    }
}
