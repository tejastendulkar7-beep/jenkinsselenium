pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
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
                withSonarQubeEnv('SonarCLoud') {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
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
        stage('Docker Build') {
    steps {
        sh '''
            docker build -t jenkins-selenium:latest .
        '''
    }
}

stage('Stop Old Container') {
    steps {
        sh '''
            echo "Checking running containers..."

            docker ps

            if docker ps -a --format '{{.Names}}' | grep -Fxq 'jenkins-selenium'; then
                echo "Existing container found"

                docker stop jenkins-selenium || true
                docker rm jenkins-selenium
            else
                echo "No existing application container found"
            fi
        '''
    }
}

stage('Deploy') {
    steps {
        sh '''
            docker run -d \
              --name jenkins-selenium \
              -p 8081:80 \
              --restart unless-stopped \
              jenkins-selenium:latest
        '''
    }
}
    stage('Selenium Tests') {
            steps {
                sh '''
                    sleep 10
                    mvn test -Dtest=com.example.jenkinsselenium.DeploymentUITest
                '''
            }
            
        }
    }}
