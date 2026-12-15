pipeline {

    agent none

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {

        stage('Checkout, Build and SonarCloud') {

            agent {
                label 'Jenkins-Agent'
            }

            stages {

                stage('Checkout') {
                    steps {
                        git branch: 'main',
                            url: 'https://github.com/tejastendulkar7-beep/jenkinsselenium.git'
                    }
                }

                stage('Build') {
                    steps {
                        sh '''
                            export MAVEN_OPTS="-Xms128m -Xmx384m"
                            mvn clean package -DskipTests
                        '''
                    }
                }

                stage('SonarCloud Analysis') {
                    steps {
                        withSonarQubeEnv('SonarCLoud') {
                            sh '''
                                export MAVEN_OPTS="-Xms128m -Xmx384m"
                                export SONAR_SCANNER_JAVA_OPTS="-Xms128m -Xmx512m"

                                mvn org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                                -Dsonar.projectKey=jenkins-cloud_jenkins-cloud \
                                -Dsonar.organization=jenkins-cloud
                            '''
                        }
                    }
                }

                stage('Save Workspace') {
                    steps {
                        stash name: 'application',
                              includes: '**/*',
                              excludes: '.git/**'
                    }
                }
            }
        }

        stage('Quality Gate') {
            agent {
                label 'Jenkins-Agent'
            }
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Build and Deployment') {

            agent {
                label 'deployment-agent'
            }

            stages {

                stage('Restore Workspace') {
                    steps {
                        deleteDir()
                        unstash 'application'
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
                            echo "Checking existing containers..."
                            docker ps -a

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
                            echo "Waiting for application to start..."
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
                                echo "$DOCKER_PASS" | docker login \
                                  -u "$DOCKER_USER" \
                                  --password-stdin

                                docker tag jenkins-selenium:latest tejasdocker12/vpa-prod:latest
                                docker tag jenkins-selenium:latest tejasdocker12/vpa-prod:${BUILD_NUMBER}

                                IMAGE_ID=$(docker inspect --format='{{.Id}}' tejasdocker12/vpa-prod:${BUILD_NUMBER})

                                echo "=========================================="
                                echo "IMAGE ID FOR GOCD: ${IMAGE_ID}"
                                echo "IMAGE TAGS:"
                                echo "tejasdocker12/vpa-prod:latest"
                                echo "tejasdocker12/vpa-prod:${BUILD_NUMBER}"
                                echo "=========================================="

                                docker push tejasdocker12/vpa-prod:latest
                                docker push tejasdocker12/vpa-prod:${BUILD_NUMBER}
                            '''
                        }
                    }
                }
            }
        }
    }

    post {
        success {
            echo 'CI/CD Pipeline completed successfully!'
        }

        failure {
            echo 'CI/CD Pipeline failed. Check stage logs.'
        }

        always {
            echo "Build Number: ${env.BUILD_NUMBER}"
        }
    }
}