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
                    // credentialsId: 'github-creds',
                    url: 'https://github.com/tejastendulkar7-beep/jenkinsselenium.git'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean package -DskipTests'
            }
        }
    }
}
