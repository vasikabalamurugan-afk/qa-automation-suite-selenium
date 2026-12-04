// Needs on the agent: Docker (with compose v2), Maven + JDK 17 tools configured in Jenkins
// (names below: 'Maven3', 'JDK17'), and the Allure Jenkins plugin for the report step.
pipeline {
    agent any

    tools {
        maven 'Maven3'
        jdk 'JDK17'
    }

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    triggers {
        cron('H 2 * * *')   // nightly
    }

    parameters {
        choice(name: 'BROWSER', choices: ['chrome', 'firefox'], description: 'Browser for UI tests')
        string(name: 'TEST_GROUPS', defaultValue: 'api,db,ui', description: 'TestNG groups to run')
        string(name: 'THREADS', defaultValue: '4', description: 'Parallel threads')
    }

    stages {
        stage('Start Selenium Grid') {
            steps {
                sh 'docker compose up -d selenium-hub chrome firefox'
                sh './docker/wait-for-grid.sh http://localhost:4444'
            }
        }

        stage('Run tests') {
            steps {
                sh """
                    mvn -B clean test \
                      -Dgrid.url=http://localhost:4444 \
                      -Dbrowser=${params.BROWSER} \
                      -Dgroups=${params.TEST_GROUPS} \
                      -DthreadCount=${params.THREADS}
                """
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            allure includeProperties: false, results: [[path: 'target/allure-results']]
            archiveArtifacts artifacts: 'target/screenshots/**', allowEmptyArchive: true
            sh 'docker compose down -v || true'
        }
    }
}
