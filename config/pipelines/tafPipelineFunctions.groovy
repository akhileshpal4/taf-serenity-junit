def runGradle(List<String> arguments) {
    boolean unix = isUnix()
    List<String> environment = []
    List<String> references = []
    arguments.eachWithIndex { String argument, int index ->
        if (argument == null || argument.contains('\r') || argument.contains('\n') ||
                (!unix && argument.contains('"'))) {
            error('Unsupported Gradle argument: null, line breaks, and Windows double quotes are not allowed.')
        }
        String key = "TAF_GRADLE_ARG_${index}"
        environment.add("${key}=${argument}".toString())
        references.add(unix ? '"$' + key + '"' : '"%' + key + '%"')
    }
    // Expand values only once, without embedding parameter values in shell source.
    withEnv(environment) {
        String command = references.join(' ')
        if (unix) {
            sh(script: 'sh ./gradlew ' + command, label: 'Gradle wrapper')
        } else {
            bat(script: '@setlocal DisableDelayedExpansion\r\n@gradlew.bat ' + command, label: 'Gradle wrapper')
        }
    }
}

def buildHtmlReport() {
    publishHTML([
            allowMissing        : false,
            alwaysLinkToLastBuild: true,
            keepAll             : true,
            reportDir           : 'target/site/serenity/',
            reportFiles         : 'index.html',
            reportName          : 'Test Results',
            reportTitles        : 'Automation Report'
    ])
}

def sendEmailNotification(String subject, String recipients) {
    if (!recipients?.trim()) {
        error('Email notifications are enabled, but no recipients are configured.')
    }
    emailext(
            subject: subject,
            to: recipients,
            mimeType: 'text/plain',
            body: "${env.JOB_NAME} #${env.BUILD_NUMBER}: ${currentBuild.currentResult}\n" +
                    "Build: ${env.BUILD_URL}\nReport: ${env.BUILD_URL}Test_20Results/"
    )
}

def buildReports(Map properties) {
    buildHtmlReport()
    archiveArtifacts(artifacts: 'target/site/serenity/**', allowEmptyArchive: false)
    sendEmailNotification("${properties.projectName}: ${properties.resultsSubject}".toString(),
            properties.pipelineOwnerEmail?.toString())
}

return this
