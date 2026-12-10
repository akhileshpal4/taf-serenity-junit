package com.akhilesh.test.utils;

import net.serenitybdd.model.environment.ConfiguredEnvironment;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;

import java.util.Properties;

public class SerenityPropertyHelper {
    private SerenityPropertyHelper() {
    }

    public static Properties getProperties() {
        return ConfiguredEnvironment.getEnvironmentVariables().getProperties();
    }

    public static String getProperty(String propertyName) {
        return ConfiguredEnvironment.getEnvironmentVariables().getProperty(propertyName);
    }

    public static String getEnvProperty(String envPropertyName) {
        return EnvironmentSpecificConfiguration.from(ConfiguredEnvironment.getEnvironmentVariables()).getProperty(envPropertyName);
    }

    public static String getEnvProperty(String envPropertyName, String defaultValue) {
        String value = null;
        try {
            value = EnvironmentSpecificConfiguration.from(ConfiguredEnvironment.getEnvironmentVariables()).getProperty(envPropertyName);
        } catch (Exception e) {
            value = defaultValue;
        }
        return value;
    }

    public static String getPropertyWithSerenityDefault(String propertyName) {
        return getPropertyWithSerenityDefault(propertyName, null);
    }

    public static String getPropertyWithSerenityDefault(String propertyName, String defaultValue) {
        String value = System.getProperty(propertyName);
        if (null == value) {
            value = SerenityPropertyHelper.getProperty(propertyName);
            if (null == value) {
                value = defaultValue;
            }
            if (null != value) {
                System.setProperty(propertyName, value);
            }
        }
        return value;
    }

    public static void main(String[] args) {
        System.out.println("akhi:" + SerenityPropertyHelper.getPropertyWithSerenityDefault("webdriver.timeouts.implicitlywait"));
    }
}
