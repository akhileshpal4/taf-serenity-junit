package com.akhilesh.test.dataobjects.ui;

import com.akhilesh.test.dataobjects.common.BaseTestContext;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UiTestContext extends BaseTestContext {

    // UI Test Data
    private String username;
    private String password;
    private String email;
    private String firstName;
    private String lastName;
    private String expectedMessage;
    private boolean shouldLoginSucceed;

    //GreenKart Test Data
    private Map<String, Integer> productQuantityMap;
    private String country;
    private String expectedConfirmationMessage;

}
