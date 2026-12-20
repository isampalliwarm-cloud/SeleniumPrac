pipeline {
    agent { label 'linux' }

    tools {
        jdk 'Java21'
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
                sh 'java -version'
                sh 'mvn -version'
                sh 'mvn -B -f Selenium/pom.xml clean verify'
            }
        }

        stage('Archive runtime bundle') {
            steps {
                archiveArtifacts artifacts: 'Selenium/target/distribution/**', fingerprint: true
            }
        }

        stage('Deploy and run on VM') {
            steps {
                script {
                    def requiredSettings = ['DEPLOY_HOST', 'DEPLOY_USER', 'DEPLOY_DIR']
                    def missingSettings = requiredSettings.findAll { !env[it]?.trim() }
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
                }
                sshagent(credentials: ['selenium-vm-ssh']) {
                    sh '''
                        set -eu
                        BUNDLE='Selenium/target/distribution'
                        set -- "$BUNDLE"/*.jar
                        if [ "$#" -ne 1 ] || [ ! -f "$1" ]; then
                            echo 'Expected exactly one application JAR in the runtime bundle' >&2
                            exit 1
                        fi
                        APP_JAR=${1##*/}
                        case "$APP_JAR" in
                            *[!A-Za-z0-9._-]*) echo 'Unexpected application JAR filename' >&2; exit 1 ;;
                        esac
                        case "$GIT_COMMIT" in
                            ''|*[!A-Fa-f0-9]*) echo 'Unexpected Git commit identifier' >&2; exit 1 ;;
                        esac

                        REMOTE="$DEPLOY_USER@$DEPLOY_HOST"
                        RELEASE_DIR="$DEPLOY_DIR/$GIT_COMMIT"
                        ssh -o BatchMode=yes "$REMOTE" "mkdir -p '$RELEASE_DIR'"
                        scp -o BatchMode=yes -r "$BUNDLE/." "$REMOTE:$RELEASE_DIR/"
                        ssh -o BatchMode=yes "$REMOTE" "cd '$RELEASE_DIR' && java -cp '$APP_JAR:lib/*' org.example.seleniuminterview.SeleniumInterviewExamples"
                    '''
                }
            }
        }
    }
}