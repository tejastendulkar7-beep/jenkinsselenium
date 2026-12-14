pipeline {
    agent any

    // tools {
    //     maven 'Maven3'
    //     jdk 'JDK17'
    // }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    // credentialsId: 'github-creds'
                    url: 'https://github.com/tejastendulkar7-beep/jenkinsselenium.git'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }
         stage('SonarCloud Analysis') {
            steps {
                withSonarQubeEnv('SonarCloud') {
                    sh '''
                        mvn sonar:sonar \
                        -Dsonar.projectKey=jenkins-cloud_jenkins-cloud \
                        -Dsonar.organization=jenkins-cloud
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
    }
}