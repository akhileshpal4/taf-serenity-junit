#!/bin/groovy

// Defines all global variables here.
final String JOB_PARAM_FILE_NAME = 'config/settings/JenkinsJobsParams.yaml',
             BASE_CONFIG_FILE_NAME = 'config/settings/JenkinsParameters.yaml',
             QTEST_CONFIG_NAME = 'src/test/resources/config.properties'

// Names of keys as they appear in different property files
final String KEY_BRANCH = 'gitbranch', KEY_FEATURE = 'feature', KEY_TAF_SUITE = 'qtest.tafsuite.name',
             KEY_TEST_ENV = 'environment', KEY_WD_RMT_DRIVER = 'webdriverRemoteDriver', KEY_TEST_TYPE = 'testType',
             KEY_WD_BROWSER_VERS = 'webdriverRemoteBrowserVersion', KEY_J_TRGGRD_BY = 'jenkins.triggered.by',
             KEY_TAGS = 'dataTags', KEY_JUNIT_TAGS = 'tags', KEY_QT_HOOK_DISABLED = 'qtest.listener.disabled', KEY_QT_KEY = 'qTestKey',
             KEY_QT_AUTH_TKN = 'qtest.authorization.bearertoken', KEY_QT_PROJ_ID = 'qtest.project.id',
             KEY_QT_MODULE_ID = 'qtest.parent.module', KEY_QT_SUITE_ID = 'qtest.testsuite.id',
             KEY_NOTIF_DISABLED = 'emailNotificationsDisabled', KEY_JOB_OWNER = 'pipelineOwnerEmail',
             KEY_EML_TO_SUCCESS = 'toEmailSuccess'

// Define all reusable functions here.
Map loadPropsFromConfigs(String jobParamsFile, String... propertyFiles) {
    Map properties = [:]
    int mergedFileCount = 0
    if (propertyFiles != null && propertyFiles.length > 0) {
        //noinspection GroovyAssignabilityCheck
        propertyFiles.each { String file ->
            Map propsToMerge = loadConfigFile(file) as Map ?: [:]
            propsToMerge.findAll { it.value != null }.each { k, v ->
                properties.put(k as String, (v instanceof String) ? v.trim() : v)
            }
            mergedFileCount++
        }
    }

    // Applying job-specific overrides from JenkinsJobsParams.yaml
    List jobList = loadConfigFile(jobParamsFile) as List
    String jobName = resolvePipelineJobName()
    echo "Resolved jobName for initialization: '${jobName}'"
    def jobNode = jobList.find { it.jobName == jobName } ?: jobList.find { it.jobName == 'DEFAULT' }
    if (jobNode?.params instanceof Map) {
        jobNode.params.findAll { it.value != null }.each { k, v ->
            properties.put(k as String, (v instanceof String) ? v.trim() : v)
        }
    } else {
        echo "WARN: no params found for jobName='${jobName}' in ${jobParamsFile}"
    }

    echo "DONE: Loaded ${properties.size()} property keys from ${mergedFileCount + 1} config files."
    return properties
}

Object loadConfigFile(String fileName) {
    String normalized = fileName?.toLowerCase()
    if (normalized?.endsWith('.yaml') || normalized?.endsWith('.yml')) {
        return readYaml(file: fileName)
    }
    if (normalized?.endsWith('.properties')) {
        return readProperties(file: fileName)
    }
    error("Unsupported config format for file '${fileName}'")
}

String resolveTriggerDescription() {
    def causes = currentBuild?.getBuildCauses()
    def firstCauseWithDescription = causes?.find { it?.shortDescription }
    return firstCauseWithDescription?.shortDescription?.toString() ?: 'Unknown'
}

@SuppressWarnings('GrMethodMayBeStatic')
boolean isSensitiveKey(String key) {
    final List<String> sensitiveKeyHints = ['token', 'secret', 'password', 'bearer', 'auth', 'apikey', 'api-key', 'client.id']
    String normalized = key?.toLowerCase() ?: ''
    return sensitiveKeyHints.any { normalized.contains(it) }
}

@SuppressWarnings('GrMethodMayBeStatic')
String maskValue(Object value) {
    String raw = value?.toString() ?: ''
    return raw ? ('*' * raw.length()) : ''
}

String renderValue(String key, Object value) {
    return isSensitiveKey(key) ? maskValue(value) : (value == null ? 'null' : value.toString())
}

@SuppressWarnings('GrMethodMayBeStatic')
String resolveQTestRptProperty(String qtProperty, def testType, def testFeature, def environment, Map cfgSettings) {
    String typedFeature = testType ? testType : ''
    String key = qtProperty

    typedFeature = (!typedFeature && testFeature) ? "${testFeature}" :
            testFeature ? "${typedFeature}-${testFeature}" : typedFeature
    typedFeature = typedFeature.toLowerCase()
    environment = environment?.trim()

    if (typedFeature && environment) {
        key = "${environment}.${typedFeature}.${qtProperty}"
    }
    return cfgSettings.get(key)
            ?: cfgSettings.get("${environment}.${testFeature}.${qtProperty}".toString())
            ?: cfgSettings.get(qtProperty)
            ?: ''
}

String pickEnvOrCfg(String key, Map cfg) {
    // If not triggered by Cron, try initialising from the MANUAL UI params first
    if (!isCronRun() && !isGitHubPush() && params != null && params.containsKey(key)) {
        String value = params.get(key)?.toString()?.trim()
        if (value != null) {
            return value
        }
    }
    // FALLBACK to config values
    return cfg.get(key)?.toString()?.trim()
}

String resolvePipelineJobName() {
    final String separator = '/'
    // Multibranch child jobs are typically ".../<parent>/<branch-or-PR>"
    // Example: "folder/Insurance.PR.Merge.Validation/PR-52"
    if (env.BRANCH_NAME?.trim() && env.JOB_NAME?.contains(separator)) {
        List parts = env.JOB_NAME.tokenize(separator)
        if (parts.size() >= 2) {
            return parts[parts.size() - 2].trim()
        }
    }
    return (env.JOB_BASE_NAME ?: 'DEFAULT').trim()
}

boolean isCronRun() {
    return currentBuild.getBuildCauses('hudson.triggers.TimerTrigger$TimerTriggerCause')?.size() > 0
}

boolean isGitHubPush() {
    return currentBuild.getBuildCauses('com.cloudbees.jenkins.GitHubPushCause')?.size() > 0
}

Map getNormalizedSettings(Map cfgSettings) {
    final String KEY_BRANCH = 'gitbranch', KEY_WD_DRIVER = 'webdriver.driver', KEY_FEATURE = 'feature',
                 KEY_TAF_SUITE = 'qtest.tafsuite.name', KEY_TEST_ENV = 'environment',
                 KEY_WD_RMT_DRIVER = 'webdriverRemoteDriver', KEY_TEST_TYPE = 'testType',
                 KEY_WD_BROWSER_VERS = 'webdriverRemoteBrowserVersion', KEY_SERENITY_RPT_URL = 'serenity.report.url',
                 KEY_J_TRGGRD_BY = 'jenkins.triggered.by', KEY_TAGS = 'dataTags', KEY_JUNIT_TAGS = 'tags',
                 KEY_QT_HOOK_DISABLED = 'qtest.listener.disabled', KEY_QT_KEY = 'qTestKey',
                 KEY_QT_AUTH_TKN = 'qtest.authorization.bearertoken', KEY_QT_PROJ_ID = 'qtest.project.id',
                 KEY_QT_MODULE_ID = 'qtest.parent.module', KEY_QT_SUITE_ID = 'qtest.testsuite.id',
                 KEY_NOTIF_DISABLED = 'emailNotificationsDisabled', KEY_JOB_OWNER = 'pipelineOwnerEmail',
                 KEY_TEST_TYPES = 'testTypeOptions', FEATURE_TYPE_API = 'api',
                 KEY_BUILD_MODE = 'KEY_BUILD_MODE', KEY_MAX_WORKERS = 'MAX_WORKERS'

    Map result = [:]
    result.put(KEY_BRANCH, pickEnvOrCfg(KEY_BRANCH, cfgSettings))
    String feature = pickEnvOrCfg('KEY_FEATURE', cfgSettings)
    String maxWorkers = pickEnvOrCfg(KEY_MAX_WORKERS, cfgSettings)
    result.put(KEY_FEATURE, feature && 'all' != feature ? feature : '')
    result.put(KEY_TEST_ENV, pickEnvOrCfg(KEY_TEST_ENV, cfgSettings))
    result.put(KEY_SERENITY_RPT_URL, "${env.BUILD_URL}Test_20Results")
    result.put(KEY_J_TRGGRD_BY, env.JENKINS_TRIGGERED_BY)
    result.put(KEY_TEST_TYPE, pickEnvOrCfg('KEY_TEST_TYPE', cfgSettings))
    result.put(KEY_TAF_SUITE, "${result.get(KEY_TEST_TYPE)} ${result.get(KEY_FEATURE)}")
    result.put(KEY_TAGS, (cfgSettings.get(KEY_TEST_TYPES) as Map)?.get(result.get(KEY_TEST_TYPE) as String) as String
            ?: pickEnvOrCfg('KEY_TAGS', cfgSettings))
    result.put(KEY_JUNIT_TAGS, pickEnvOrCfg('KEY_JUNIT_TAGS', cfgSettings))
    result.put(KEY_MAX_WORKERS, maxWorkers?.isInteger() ? maxWorkers.toInteger() : -1)

    if (!(result.get(KEY_TEST_TYPE) as String)?.equalsIgnoreCase(FEATURE_TYPE_API)) {
        result.put(KEY_WD_DRIVER, 'remote')
        result.put(KEY_WD_RMT_DRIVER, pickEnvOrCfg('KEY_WD_RMT_DRIVER', cfgSettings)
                ?: cfgSettings.get(KEY_WD_RMT_DRIVER))
        result.put(KEY_WD_BROWSER_VERS, pickEnvOrCfg('KEY_WD_BROWSER_VERS', cfgSettings))
    }
    result.put(KEY_QT_HOOK_DISABLED, pickEnvOrCfg('KEY_QT_HOOK_DISABLED', cfgSettings)?.toString()?.trim()?.toLowerCase() == 'false' ? 'false' : 'true')
    result.put(KEY_QT_KEY, '')
    result.put(KEY_QT_AUTH_TKN, pickEnvOrCfg('KEY_QT_AUTH_TKN', cfgSettings)
            ?: cfgSettings.get('KEY_QT_AUTH_TKN')
            ?: cfgSettings.get(KEY_QT_AUTH_TKN))
    result.put(KEY_QT_PROJ_ID, pickEnvOrCfg('KEY_QT_PROJ_ID', cfgSettings)
            ?: cfgSettings.get('KEY_QT_PROJ_ID')
            ?: cfgSettings.get(KEY_QT_PROJ_ID))
    result.put(KEY_QT_MODULE_ID, pickEnvOrCfg('KEY_QT_MODULE_ID', cfgSettings)
            ?: resolveQTestRptProperty(KEY_QT_MODULE_ID, result.get(KEY_TEST_TYPE), result.get(KEY_FEATURE), result.get(KEY_TEST_ENV), cfgSettings))
    result.put(KEY_QT_SUITE_ID, pickEnvOrCfg('KEY_QT_SUITE_ID', cfgSettings)
            ?: resolveQTestRptProperty(KEY_QT_SUITE_ID, result.get(KEY_TEST_TYPE), result.get(KEY_FEATURE), result.get(KEY_TEST_ENV), cfgSettings))
    result.put(KEY_NOTIF_DISABLED, pickEnvOrCfg('KEY_NOTIF_DISABLED', cfgSettings)?.toString()?.trim()?.toLowerCase() == 'false' ? 'false' : 'true')
    result.put(KEY_JOB_OWNER, cfgSettings.get(KEY_JOB_OWNER))

    String envBuildMode = env.KEY_BUILD_MODE?.toString()?.trim()?.toLowerCase()
    String cfgBuildMode = pickEnvOrCfg(KEY_BUILD_MODE, cfgSettings)?.toString()?.trim()?.toLowerCase()
    // Validation mode is explicit-only: compilation and unit tests run when KEY_BUILD_MODE=validation.
    result.put(KEY_BUILD_MODE, envBuildMode ?: cfgBuildMode)
    return result
}

@SuppressWarnings('GrMethodMayBeStatic')
boolean isValidationBuild(Map cfgSettings, Map globalProps) {
    final String KEY_BUILD_MODE = 'KEY_BUILD_MODE'
    String mode = (globalProps?.get(KEY_BUILD_MODE)
            ?: cfgSettings?.get(KEY_BUILD_MODE)
            ?: '').toString().trim().toLowerCase()
    // Source validation is opt-in and must be explicitly requested.
    return mode == 'validation'
}

def buildCronTrigger(def cronDef) {
    List triggers = [githubPush()]
    if (cronDef?.trim()) {
        triggers.add(0, cron(cronDef.trim()))
        echo "Cron trigger applied:\n${cronDef}"
    } else {
        echo 'No KEY_CRON_SCHEDULE for this job. Removing the timer trigger; GitHub push trigger remains enabled.'
    }
    return pipelineTriggers(triggers)
}

void updateJobProperties(Map confSettings) {
    // Keep all managed job-level properties in one place to avoid partial overwrites.
    List managedJobProperties = [
            buildCronTrigger(confSettings?.KEY_CRON_SCHEDULE),
            buildDiscarder(logRotator(numToKeepStr: '10')),
            disableConcurrentBuilds()
    ]
    //noinspection GroovyAssignabilityCheck
    properties(managedJobProperties)
}

/** Generates and publishes an HTML report. */
void buildHtmlReport() {
    publishHTML([
            allowMissing   : false,
            alwaysLinkToLastBuild: true,
            keepAll        : true,
            reportDir      : 'target/site/serenity/',
            reportFiles    : 'index.html',
            reportName     : 'Test Results',
            reportTitles   : 'Automation Report'
    ])
}

/** Define all the parameters here */
@SuppressWarnings('GrMethodMayBeStatic')
String getParameters(Map props) {
    final String KEY_FEATURE = 'feature', KEY_WD_DRIVER = 'webdriver.driver', KEY_TAF_SUITE = 'qtest.tafsuite.name',
                 KEY_TEST_ENV = 'environment', KEY_WD_RMT_DRIVER = 'webdriverRemoteDriver',
                 KEY_WD_BROWSER_VERS = 'webdriverRemoteBrowserVersion', KEY_SERENITY_RPT_URL = 'serenity.report.url',
                 KEY_J_TRGGRD_BY = 'jenkins.triggered.by', KEY_TAGS = 'dataTags', KEY_JUNIT_TAGS = 'tags',
                 KEY_QT_HOOK_DISABLED = 'qtest.listener.disabled', KEY_QT_AUTH_TKN = 'qtest.authorization.bearertoken',
                 KEY_QT_PROJ_ID = 'qtest.project.id', KEY_QT_MODULE_ID = 'qtest.parent.module',
                 KEY_QT_SUITE_ID = 'qtest.testsuite.id', KEY_TEST_TYPE = 'testType', KEY_MAX_WORKERS = 'MAX_WORKERS'

    // Set test run parameters
    StringBuilder paramList = new StringBuilder()
    String featurePackage = props.get(KEY_FEATURE) ? "${props.get(KEY_FEATURE)}." : ''
    paramList.append("--tests 'com.edwardjones.test.testcases.${featurePackage}*'")
    paramList.append(props.get(KEY_WD_DRIVER) ? " -D${KEY_WD_DRIVER}=${props.get(KEY_WD_DRIVER)}" : '')
    paramList.append(props.get(KEY_TAF_SUITE) ? " -D${KEY_TAF_SUITE}='${props.get(KEY_TAF_SUITE)}'" : '')
    paramList.append(props.get(KEY_TEST_ENV) ? " -D${KEY_TEST_ENV}=${props.get(KEY_TEST_ENV)}" : '')
    paramList.append(props.get(KEY_WD_RMT_DRIVER) ? " -D${KEY_WD_RMT_DRIVER}=${props.get(KEY_WD_RMT_DRIVER)}" : '')
    paramList.append(props.get(KEY_WD_BROWSER_VERS) ? " -D${KEY_WD_BROWSER_VERS}=${props.get(KEY_WD_BROWSER_VERS)}" : '')
    paramList.append(props.get(KEY_SERENITY_RPT_URL) ? " -D${KEY_SERENITY_RPT_URL}=${props.get(KEY_SERENITY_RPT_URL)}" : '')
    paramList.append(" -Dqtest.tafsuite.executionType=${props.get(KEY_TEST_TYPE)}")
    paramList.append(props.get(KEY_J_TRGGRD_BY) ? " -D${KEY_J_TRGGRD_BY}='${props.get(KEY_J_TRGGRD_BY)}'" : '')
    paramList.append(props.get(KEY_TAGS) ? " -D${KEY_TAGS}='${props.get(KEY_TAGS)}'" : '')
    paramList.append(props.get(KEY_JUNIT_TAGS) ? " -D${KEY_JUNIT_TAGS}='${props.get(KEY_JUNIT_TAGS)}'" : '')

    // Set qTest properties
    if (props.get(KEY_QT_HOOK_DISABLED) == 'false') {
        paramList.append(" -D${KEY_QT_HOOK_DISABLED}=${props.get(KEY_QT_HOOK_DISABLED)}")
        paramList.append(" -D${KEY_QT_AUTH_TKN}='${props.get(KEY_QT_AUTH_TKN)}'")
        paramList.append(" -D${KEY_QT_PROJ_ID}='${props.get(KEY_QT_PROJ_ID)}'")
        paramList.append(" -D${KEY_QT_MODULE_ID}=${props.get(KEY_QT_MODULE_ID)}")
        paramList.append(" -D${KEY_QT_SUITE_ID}=${props.get(KEY_QT_SUITE_ID)}")
    }
    if (props.get(KEY_MAX_WORKERS) > 0) {
        paramList.append(" --max-workers=${props.get(KEY_MAX_WORKERS)}")
    }
    return paramList.toString()
}

def runSourceValidation(Map props) {
    String testEnv = props.get('environment')?.toString()?.trim()
    String safeEnv = testEnv ? testEnv : 'dev'
    tafPipelineFunctions.runTheGradleBuildArtifactFactoryPlugin("clean testClasses unitTest --stacktrace -Denvironment=${safeEnv}")
}

/**
 * This function builds a command to Run Tests and executes it.
 */
def runWithGradleParameters(Map props) {
    final String cmdLine = getParameters(props)
    tafPipelineFunctions.runTheGradleBuildArtifactFactoryPlugin("clearReports test ${cmdLine} reports aggregate --info --stacktrace")
}

void printMapValues(List<String> keys, Map map) {
    keys.each { k -> println("${k} value resolved in run-time as '${renderValue(k, map.get(k))}'") }
}

void sendEmailNotification(String buildName, String status, Map props, Map conf) {
    final String KEY_NOTIF_DISABLED = 'emailNotificationsDisabled', JOB_OWNER = props.get('pipelineOwnerEmail'),
                 KEY_EML_TO_SUCCESS = 'toEmailSuccess', KEY_EML_TO_FAIL = 'toEmailFail',
                 KEY_EML_TO_BROKEN = 'toEmailUnstable'
    String toEmail

    switch (status.toUpperCase()) {
        case 'SUCCESS':
            toEmail = conf.get(KEY_EML_TO_SUCCESS)
            break
        case 'UNSTABLE':
            toEmail = conf.get(KEY_EML_TO_BROKEN)
            break
        case 'FAILURE':
            toEmail = conf.get(KEY_EML_TO_FAIL)
            break
        case 'BROKEN':
            toEmail = conf.get(KEY_EML_TO_BROKEN)
            break
        default:
            toEmail = JOB_OWNER
            break
    }

    if (props.get(KEY_NOTIF_DISABLED) == 'false') {
        println("Pipeline owner: '${JOB_OWNER}'")
        println("Distribution list: '${toEmail}'")
        tafPipelineFunctions.sendEmailNotification("${conf.get('resultSubject')} Build ${status.toUpperCase()}: ${buildName}",
                "${JOB_OWNER},${toEmail}")
    }
}

// Pipeline global variables
Map confSettings = [:], globalProperties = [:]
/*** Pipeline script for building and testing the project.
 ** This pipeline performs the following steps:
 * 1. agent: 'agent any' will choose an available Jenkins node. Alternatively, specify a node, label, or use a Docker container as agent.
 * 2. environment: sets variable JENKINS_TRIGGERED_BY for qTest listener context.
 * Source Execution values: [User Initiated, Pipeline, Scheduled]. qTest.properties.execsource = true.
 * 3. parameters: allows users to input values at runtime, making the pipeline flexible.
 * Note: Not all projects need qTest parameters. qTest properties may be passed when scheduling the job or fetched from src/test/resources/config.properties.
 * JenkinsParameters.yaml does not contain qTest parameters.
 * 4. triggers: triggers build on GitHub push and applies cron schedule if defined in KEY_CRON_SCHEDULE.
 * 5. tools: specifies required tools and versions (e.g., JDK 1.7). Other tools like Maven, Gradle, or custom installations can also be specified.
 * 6. options: options that help the pipeline execute successfully (skipDefaultCheckout, buildDiscarder, disableConcurrentBuilds, timestamps).
 * 7. stages: defines discrete steps or phases in the pipeline, such as loading configuration, showing inputs, cleaning workspace, checkout, building, testing, and reporting.
 * 8. post: post-condition blocks define actions based on the outcome of the pipeline (success, failure, always, etc.), including notifications.***/
//noinspection GroovyUnusedAssignment
@Library('taf-pipeline-library') _
pipeline {
    agent any
    parameters {
        gitParameter(name: 'gitbranch', description: '<B>REQUIRED</B>. The target branch in GIT', branchFilter: 'origin/(.*)', quickFilterEnabled: true, defaultValue: 'main',
                selectedValue: 'DEFAULT', sortMode: 'ASCENDING_SMART', type: 'PT_BRANCH')
        choice(name: 'environment', choices: ['uat', 'dev', 'preprod', 'prod'], description: '<B>REQUIRED</B>. The test environment against which to launch the tests.')
        choice(name: 'KEY_WD_RMT_DRIVER', choices: ['', 'edge', 'chrome', 'firefox', 'safari'], description: '(<I>Optional</I>) The browser for the remote UI session. Ignored, if the feature is <B>api</B>.')
        string(name: 'KEY_WD_BROWSER_VERS', description: '(<I>Optional</I>) The browser version for the remote session.', defaultValue: '', trim: true)
        choice(name: 'KEY_FEATURE', choices: ['all', 'ui', 'api'], description: '<B>REQUIRED</B>. The name of a sub-namespace representing a feature to run')
        choice(name: 'KEY_TEST_TYPE', choices: ['', 'Smoke', 'Regression'], description: '(<I>Optional</I>) Test priority preset options.')
        string(name: 'KEY_TAGS', description: '(<I>Optional</I>) Additional test tags to filter data-driven test iterations.', defaultValue: '', trim: true)
        string(name: 'KEY_JUNIT_TAGS', description: '(<I>Optional, for backward compatibility</I>) Additional JUnit test tags to filter tests.', defaultValue: '', trim: true)
        string(name: 'MAX_WORKERS', defaultValue: '-1', description: 'Max number of Gradle Worker JVMs. If the value is less than 1, the limit preconfigured on the Jenkins agent will apply.')
        booleanParam(name: 'KEY_NOTIF_DISABLED', description: 'Skip sending email notifications with the status and execution results.', defaultValue: true)
        booleanParam(name: 'KEY_QT_HOOK_DISABLED', description: 'Skip posting results to qTest. (<I>If checked, the values of the QTEST-only params below will be ignored.</I>)', defaultValue: true)
        string(name: 'KEY_QT_AUTH_TKN', description: '(<I><B>QTEST-only</B>, Optional</I>) Authorization token needed to interact with the qTest API. (<I>If omitted, the value from the config will be used.</I>)', defaultValue: '', trim: true)
        string(name: 'KEY_QT_PROJ_ID', description: '(<I><B>QTEST-only</B>, Optional</I>) ID of the qTest project. (<I>If omitted, the value from the config will be used.</I>)', defaultValue: '', trim: true)
        string(name: 'KEY_QT_MODULE_ID', description: '(<I><B>QTEST-only</B>, Optional</I>) qTest parent folder module to contain test definitions. (<I>If omitted, the value will be derived from the selected <B>Feature</B> and <B>Test Type</B>.</I>)', defaultValue: '', trim: true)
        string(name: 'KEY_QT_SUITE_ID', description: '(<I><B>QTEST-only</B>, Optional</I>) qTest test suite to contain test results. (<I>If omitted, the value will be derived from the selected <B>Feature</B> and <B>Test Type</B>.</I>)', defaultValue: '', trim: true)
    }
    tools {
        jdk 'JDK 21'
    }
    options {
        // Skips the default SCM checkout process. Useful when you need a custom checkout behavior or if the checkout is handled in a stage.
        skipDefaultCheckout()
        // Auto discards old builds, keeping the latest N. Helps manage disk space. Customize with 'daysToKeepStr', 'artifactDaysToKeepStr', etc.
        buildDiscarder(logRotator(numToKeepStr: '10'))
        // Prevents concurrent execution of the pipeline runs for the same job, ensuring resources are not overwhelmed.
        disableConcurrentBuilds()
        // Adds timestamps to console output, aiding in debugging and performance monitoring.
        timestamps()
    }
    stages {
        stage('Load configuration') {
            steps {
                // Ensure workspace files exist before reading YAML/properties configs.
                checkout scm
                script {
                    env.JENKINS_TRIGGERED_BY = resolveTriggerDescription()
                    // Load settings from multiple configuration and property files
                    confSettings = loadPropsFromConfigs(JOB_PARAM_FILE_NAME, BASE_CONFIG_FILE_NAME, QTEST_CONFIG_NAME)
                    // Normalize Properties
                    globalProperties = getNormalizedSettings(confSettings)
                    // Load cron triggers and other options from the config and update the job properties accordingly
                    updateJobProperties(confSettings)
                }
            }
        }
        stage('Validate source (PR/Merge)') {
            when {
                expression { isValidationBuild(confSettings, globalProperties) }
            }
            options {
                timeout(time: 10, unit: 'MINUTES')
            }
            steps {
                script {
                    println('Validation mode enabled. Compiling sources and running all unit tests.')
                    runSourceValidation(globalProperties)
                }
            }
            post {
                always {
                    junit testResults: 'build/test-results/unitTest/*.xml', allowEmptyResults: true
                }
            }
        }
        stage('Show inputs') {
            when {
                expression { !isValidationBuild(confSettings, globalProperties) }
            }
            steps {
                script {
                    printMapValues([KEY_BRANCH, KEY_TEST_ENV, KEY_J_TRGGRD_BY, KEY_FEATURE, KEY_WD_RMT_DRIVER, KEY_WD_BROWSER_VERS,
                                    KEY_TAGS, KEY_JUNIT_TAGS, KEY_TAF_SUITE, KEY_TEST_TYPE], globalProperties)
                    if (globalProperties.get(KEY_QT_HOOK_DISABLED) == 'false') {
                        println('Reporting to qTest is ENABLED')
                        printMapValues([KEY_QT_KEY, KEY_QT_PROJ_ID, KEY_QT_AUTH_TKN, KEY_QT_MODULE_ID, KEY_QT_SUITE_ID], globalProperties)
                    } else {
                        println('Reporting to qTest is DISABLED')
                    }
                    if (globalProperties.get(KEY_NOTIF_DISABLED) == 'false') {
                        println('E-mailed notifications are ENABLED')
                        printMapValues([KEY_JOB_OWNER], globalProperties)
                    } else {
                        println('E-mailed notifications are DISABLED')
                    }
                }
            }
        }
        stage('Initialize and Execute') {
            when {
                expression { !isValidationBuild(confSettings, globalProperties) }
            }
            steps {
                script {
                    String wdRemoteDriver = globalProperties.get(KEY_WD_RMT_DRIVER)
                    String buildName = globalProperties.get(KEY_TAF_SUITE)
                    String envParameter = globalProperties.get(KEY_TEST_ENV)
                    String tags = (globalProperties.get(KEY_TAGS) ? "-D${KEY_TAGS}='${globalProperties.get(KEY_TAGS)}' " : '') +
                            (globalProperties.get(KEY_JUNIT_TAGS) ? "-D${KEY_JUNIT_TAGS}='${globalProperties.get(KEY_JUNIT_TAGS)}'" : '')
                    String nodeLabel = tafPipelineFunctions.determineNodeLabel(envParameter)
                    tags = tags ? "${tags} " : ''
                    node(nodeLabel) {
                        println("Stages are running on node ${env.NODE_NAME} label ${nodeLabel}")
                        stage('Clean Workspace') {
                            // A stage to clean the workspace before starting the build
                            dir('src') {
                                deleteDir()
                            }
                            // Remove stale JUnit XML so an early Gradle failure can't publish previous results
                            dir('build/test-results') {
                                deleteDir()
                            }
                            // Sets a custom display name for the build
                            // Added gitBranch to the displayName
                            currentBuild.displayName = "${envParameter} | ${buildName} " +
                                    "v${env.BUILD_NUMBER} [${globalProperties.get(KEY_BRANCH)}] " +
                                    "${wdRemoteDriver}${tags}"
                            currentBuild.description = "${buildName} ${tags}"
                        }
                        stage('Checkout from GitHub') {
                            checkout scm
                        }
                        // Additional stages would follow a similar structure, tailored to your build, test, deploy processes, etc.
                        stage('Build and Run Tests') {
                            try {
                                runWithGradleParameters(globalProperties)
                            } catch (Exception e) {
                                println("Exception occurred: ${e}\n\nERROR: Build and test stage failed")
                                currentBuild.result = 'FAILURE'
                            } finally {
                                try {
                                    // Exposes per-test results/history via Jenkins testReport API (used by AI triage)
                                    junit(allowEmptyResults: true, skipMarkingBuildUnstable: true,
                                            skipPublishingChecks: true, testResults: 'build/test-results/test/*.xml')
                                } catch (Exception e) {
                                    println("WARN: Publishing JUnit results failed:\n${e}")
                                }

                                if (globalProperties.get(KEY_NOTIF_DISABLED) == 'false') {
                                    Map rptProps = [
                                            resultsSubject    : "${globalProperties.get(KEY_TAF_SUITE)}",
                                            projectName       : "${confSettings.get('projectName')}",
                                            pipelineOwnerEmail: "${globalProperties.get(KEY_JOB_OWNER)},${confSettings.get(KEY_EML_TO_SUCCESS)}"
                                    ]
                                    println('Building and sending reports...')
                                    try {
                                        tafPipelineFunctions.buildReports(rptProps)
                                    } catch (Exception e) {
                                        println("ERROR: Building reports and sending notifications failed:\n${e}")
                                        currentBuild.result = 'FAILURE'
                                    }
                                } else {
                                    println('Only building the HTML report...')
                                    try {
                                        buildHtmlReport()
                                    } catch (Exception e) {
                                        println("ERROR: Building the HTML report failed:\n${e}")
                                        currentBuild.result = 'FAILURE'
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    post {
        always {
            script {
                String buildResult = currentBuild.currentResult ?: 'SUCCESS'
                println("Build result: ${buildResult}.")
                if (!isValidationBuild(confSettings, globalProperties)) {
                    sendEmailNotification(currentBuild.fullDisplayName as String, buildResult,
                            globalProperties, confSettings)
                } else {
                    println('Validation mode build: skipping email notification.')
                }
            }
        }
    }
}