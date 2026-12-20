pipeline {
    agent { label 'linux' }

    tools {
        jdk 'Java11'
        maven 'Maven3'
    }

    options {
        skipDefaultCheckout(true)
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build and verify') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'mvn -B -f Selenium/pom.xml clean verify'
            }
        }

        stage('Archive runtime bundle') {
            steps {
                archiveArtifacts artifacts: 'Selenium/target/distribution/**', fingerprint: true
            }
        }

        stage('Deploy and run on VM') {
            when {
                expression {
                    return env.DEPLOY_HOST?.trim() || env.DEPLOY_USER?.trim() || env.DEPLOY_DIR?.trim()
                }
            }
            steps {
                script {
                    def requiredSettings = ['DEPLOY_HOST', 'DEPLOY_USER', 'DEPLOY_DIR']
                    def missingSettings = requiredSettings.findAll { !env.getProperty(it)?.trim() }
                    if (missingSettings) {
                        error("Missing Jenkins deployment settings: ${missingSettings.join(', ')}")
                    }
                    if (!(env.DEPLOY_HOST ==~ /[A-Za-z0-9.-]+/)) {
                        error('DEPLOY_HOST must be a DNS name or IPv4 address')
                    }
                    if (!(env.DEPLOY_USER ==~ /[A-Za-z0-9._-]+/)) {
                        error('DEPLOY_USER contains unsupported characters')
                    }
                    if (!(env.DEPLOY_DIR ==~ /\/[A-Za-z0-9._\/-]+/) || env.DEPLOY_DIR.split('/').contains('..')) {
                        error('DEPLOY_DIR must be a safe absolute Linux path')
                    }
                    if (!(env.GIT_COMMIT ==~ /[A-Fa-f0-9]+/)) {
                        error('Unexpected Git commit identifier')
                    }
                }
                withCredentials([sshUserPrivateKey(credentialsId: 'selenium-vm-ssh', keyFileVariable: 'SSH_KEY_FILE')]) {
                    bat '''
                        @echo off
                        setlocal EnableDelayedExpansion
                        set "BUNDLE=Selenium/target/distribution"
                        set "JAR_COUNT=0"
                        set "APP_JAR="
                        for %%F in ("%BUNDLE%/*.jar") do (
                            if exist "%%~fF" (
                                set /a JAR_COUNT+=1
                                set "APP_JAR=%%~nxF"
                            )
                        )
                        if not "!JAR_COUNT!"=="1" (
                            echo Expected exactly one application JAR in the runtime bundle 1>&2
                            exit /b 1
                        )
                        echo(!APP_JAR!| findstr /R /C:"^[A-Za-z0-9._-][A-Za-z0-9._-]*$" >nul
                        if errorlevel 1 (
                            echo Unexpected application JAR filename 1>&2
                            exit /b 1
                        )

                        set "REMOTE=%DEPLOY_USER%@%DEPLOY_HOST%"
                        set "RELEASE_DIR=%DEPLOY_DIR%/%GIT_COMMIT%"
                        ssh -o BatchMode=yes -i "%SSH_KEY_FILE%" "!REMOTE!" "mkdir -p '!RELEASE_DIR!'"
                        if errorlevel 1 exit /b 1
                        scp -o BatchMode=yes -i "%SSH_KEY_FILE%" -r "%BUNDLE%/." "!REMOTE!:!RELEASE_DIR!/"
                        if errorlevel 1 exit /b 1
                        ssh -o BatchMode=yes -i "%SSH_KEY_FILE%" "!REMOTE!" "cd '!RELEASE_DIR!' && java -cp '!APP_JAR!:lib/*' org.example.seleniuminterview.SeleniumInterviewExamples"
                    '''
                }
            }
        }
    }
}
