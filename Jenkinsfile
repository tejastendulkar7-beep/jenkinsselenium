pipeline {

    agent none

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout()
    }

    environment {
        DOCKER_REPO = 'tejasdocker12/vpa-prod'
        TEST_CONTAINER = 'jenkins-selenium'

        MAVEN_OPTS = '-Xms128m -Xmx384m'
        SONAR_SCANNER_JAVA_OPTS = '-Xms128m -Xmx512m'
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
                            mvn clean package -DskipTests
                        '''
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
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Docker Build and Testing') {

            agent {
                label 'Jenkins-Agent'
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
                            set -e

                            echo "Building Docker image..."

                            docker build \
                                -t "$DOCKER_REPO:$BUILD_NUMBER" .
                        '''
                    }
                }

                stage('Start Test Container') {
                    steps {
                        sh '''
                            set -e

                            echo "Removing previous CI test container..."

                            docker rm -f "$TEST_CONTAINER" 2>/dev/null || true

                            echo "Starting application on CI Agent port 8081..."

                            docker run -d \
                                --name "$TEST_CONTAINER" \
                                -p 127.0.0.1:8081:80 \
                                "$DOCKER_REPO:$BUILD_NUMBER"

                            docker ps
                        '''
                    }
                }

                stage('Application Health Check') {
                    steps {
                        sh '''
                            echo "Waiting for application to start..."

                            for i in $(seq 1 20); do

                                if curl -fsS \
                                    http://127.0.0.1:8081/api/status; then

                                    echo "Application is healthy"
                                    exit 0
                                fi

                                sleep 3
                            done

                            echo "Application health check FAILED"

                            docker logs "$TEST_CONTAINER"

                            exit 1
                        '''
                    }
                }

                stage('Selenium UI Tests') {
                    steps {
                        sh '''
                            echo "Running Selenium tests on CI Agent..."

                            mvn test \
                                -Dtest=com.example.jenkinsselenium.DeploymentUITest
                        '''
                    }
                }

                stage('Remove Test Container') {
                    steps {
                        sh '''
                            echo "Removing temporary test container..."

                            docker rm -f "$TEST_CONTAINER" 2>/dev/null || true
                        '''
                    }
                }

                stage('Push Tested Image') {
                    steps {
                        withCredentials([usernamePassword(
                            credentialsId: 'docker-prod',
                            usernameVariable: 'DOCKER_USER',
                            passwordVariable: 'DOCKER_PASS'
                        )]) {

                            sh '''
                                set -e

                                echo "Logging into Docker Hub..."

                                echo "$DOCKER_PASS" | docker login \
                                    -u "$DOCKER_USER" \
                                    --password-stdin

                                echo "Pushing tested Docker image..."

                                docker push "$DOCKER_REPO:$BUILD_NUMBER"

                                echo "Tagging image as latest..."

                                docker tag \
                                    "$DOCKER_REPO:$BUILD_NUMBER" \
                                    "$DOCKER_REPO:latest"

                                docker push "$DOCKER_REPO:latest"

                                docker logout
                            '''
                        }
                    }
                }

                stage('Tested Image Output') {
                    steps {
                        script {

                            def image = "${env.DOCKER_REPO}:${env.BUILD_NUMBER}"

                            def imageId = sh(
                                script: """
                                    docker image inspect \
                                    --format='{{.Id}}' '${image}'
                                """,
                                returnStdout: true
                            ).trim()

                            echo """
                            ==========================================

                            CI PIPELINE SUCCESSFUL

                            Maven Build       : PASSED
                            SonarCloud        : PASSED
                            Quality Gate      : PASSED
                            Docker Build      : PASSED
                            Health Check      : PASSED
                            Selenium UI Tests : PASSED

                            ===============================