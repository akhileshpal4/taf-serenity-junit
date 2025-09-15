package com.akhilesh.test.utils;

import com.akhilesh.test.utils.constants.AppEnvironment;
import com.akhilesh.test.utils.constants.ConfigurationKeys;
import lombok.experimental.UtilityClass;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import net.thucydides.model.util.EnvironmentVariables;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

@UtilityClass
public class AppEnvironmentUtils {
    private static AppEnvironment environment=AppEnvironment.UNDEFINED;
    private static EnvironmentVariables environmentVariables;

    public AppEnvironment getEnvironment(){
        if(tryGetEnvironment().isDefined()){
            return environment;
        }

        throw new RuntimeException(String.format(
         "Environment is not set property. the parameter (-D%s) must be from: %s",
                ConfigurationKeys.ENVIRONMENT,EnumUtils.getNames(AppEnvironment.class)
        ));
    }

    public AppEnvironment tryGetEnvironment(){
        if(!environment.isDefined()){
            environment=AppEnvironment.of(getEnvVariable().getProperty(ConfigurationKeys.ENVIRONMENT, StringUtils.EMPTY));
        }
        return environment;
    }

    public static EnvironmentVariables getEnvVariable(){
        if(Objects.isNull(environmentVariables)){
            environmentVariables= SystemEnvironmentVariables.createEnvironmentVariables();
        }
        return environmentVariables;
    }
}
