package com.akhilesh.test.utils.constants;

import com.akhilesh.test.utils.EnumUtils;

public enum AppEnvironment {
    DEV("dev"),
    UAT("uat"),
    PREPROD("preprod"),
    PROD("prod"),
    UNDEFINED("<UNDEFINED>");

    private final String envAlias;

    AppEnvironment(String envAlias){
        this.envAlias=envAlias;
    }

    public boolean isDefined(){
        return !this.equals(AppEnvironment.UNDEFINED);
    }

    public static AppEnvironment of(String envName){
        return EnumUtils.fromText(envName, AppEnvironment.class).orElse(AppEnvironment.UNDEFINED);
    }

    public AppEnvironment orElse(AppEnvironment elseValue){
        return isDefined()?this:elseValue;
    }
}
