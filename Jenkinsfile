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
    stage('Push Image') {
            steps {
                withCredentials([usernamePassword(
                    credentialsId: 'docker-prod',
                    usernameVariable: 'DOCKER_USER',
                    passwordVariable: 'DOCKER_PASS'
                )]) {
                    sh '''
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker tag jenkins-selenium:latest tejasdocker12/vpa-prod:latest
                        docker tag jenkins-selenium:latest tejasdocker12/vpa-prod:${BUILD_NUMBER}

                        IMAGE_ID=$(docker images -q tejasdocker12/vpa-prod:${BUILD_NUMBER} | head -n 1)
                        echo "=========================================="
                        echo "COPY THIS IMAGE ID FOR GOCD: ${IMAGE_ID}"
                        echo "IMAGE TAGS: tejasdocker12/vpa-prod:latest , tejasdocker12/vpa-prod:${BUILD_NUMBER}"
                        echo "=========================================="

                        docker push tejasdocker12/vpa-prod:latest
                        docker push tejasdocker12/vpa-prod:${BUILD_NUMBER}
                    '''
                }
            }
        } 

    }}
