package com.akhilesh.test.utils.controllers;

import com.akhilesh.test.common.constants.TestStatusTag;
import com.akhilesh.test.common.constants.TestTagCategory;
import com.akhilesh.test.dataobjects.common.TestTag;
import com.akhilesh.test.extensions.exception.DetailedTestAbortException;
import com.akhilesh.test.utils.EnumUtils;
import com.akhilesh.test.utils.constants.ConfigurationKeys;
import lombok.experimental.UtilityClass;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.ListUtils;
import org.apache.commons.lang3.StringUtils;
import org.opentest4j.TestAbortedException;

import java.util.List;

@UtilityClass
public class TagProcessor {

    public static void assumeTestRunnable(String tagDefinitions){
        final String tagProperty=System.getProperty(ConfigurationKeys.DATA_TAGS,StringUtils.EMPTY);
        TagWallet inputTag=TagWallet.initFrom(tagProperty);
        TagWallet testCaseTag=TagWallet.initFrom(tagDefinitions);

        //Skip if any black tag present
        if(!testCaseTag.blackTags.isEmpty()){
            throwTagMatchingException(null,testCaseTag.blackTags);
        }

        //no input tag
        if(inputTag.allTags.isEmpty()){
            //skip any gray tag
            if(!testCaseTag.grayTags.isEmpty()){
                throwTagMatchingException(null,testCaseTag.grayTags);
            }
            //run the test
            return;
        }

        //input contains gray tag
        if(!inputTag.grayTags.isEmpty()){
            //if case has no gray tag or non matching gray tag then skip
            if(testCaseTag.grayTags.isEmpty()|| ListUtils.intersection(testCaseTag.grayTags,inputTag.grayTags).isEmpty()){
                throwTagMatchingException(TestStatusTag.NO_MATCH,inputTag.grayTags);
            }
        }

        //input do not contain any gray tag
        if(inputTag.grayTags.isEmpty()){
            //skip any gray tag found in test case
            if(!testCaseTag.grayTags.isEmpty()){
                throwTagMatchingException(null,testCaseTag.grayTags);
            }
        }

        //input contains white tag
        if(!inputTag.whiteTags.isEmpty()){
            //if case has no white tag or non matching white tag then skip
            if(testCaseTag.whiteTags.isEmpty()|| ListUtils.intersection(testCaseTag.whiteTags,inputTag.whiteTags).isEmpty()){
                throwTagMatchingException(TestStatusTag.NO_MATCH,inputTag.whiteTags);
            }
        }

    }

    private static void throwTagMatchingException(TestStatusTag reason,List<TestTag> testTags){
        if(CollectionUtils.isEmpty(testTags)){
            throw new TestAbortedException("invalid test tag were provided");
        }

        TestStatusTag matchedStatus=reason;
        if(matchedStatus==null){
            matchedStatus=EnumUtils.getNames(TestStatusTag.class).stream()
                    .filter(status-> StringUtils.equalsIgnoreCase(status.getTagName(),testTags.get(0).getTagName()))
                    .findFirst().orElse(TestStatusTag.NO_MATCH);
        }
        throw new DetailedTestAbortException(matchedStatus,testTags);
    }

    private record TagWallet(
            List<TestTag> whiteTags,
            List<TestTag> grayTags,
            List<TestTag> blackTags,
            List<TestTag> allTags
    ){
        public static TagWallet initFrom(String tagDefinitions){
            List<TestTag> allTags=TestTag.initFrom(tagDefinitions);
            return new TagWallet(
                    allTags.stream().filter(t->t.getCategory() ==TestTagCategory.WHITE).toList(),
                    allTags.stream().filter(t->t.getCategory()==TestTagCategory.GREY).toList(),
                    allTags.stream().filter(t->t.getCategory()==TestTagCategory.BLACK).toList(),
                    allTags
            );
        }

    }
}
