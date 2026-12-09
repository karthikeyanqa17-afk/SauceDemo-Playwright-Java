pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven3'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Install Playwright Browsers') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn test-compile exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install --with-deps chromium"'
                    } else {
                        bat 'mvn test-compile exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"'
                    }
                }
            }
        }

        stage('Run Automation Tests') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn clean test -Dheadless=true'
                    } else {
                        bat 'mvn clean test -Dheadless=true'
                    }
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/junitreports/*.xml'
            archiveArtifacts artifacts: 'allure-results/**, target/surefire-reports/**', allowEmptyArchive: true
        }
    }
}