pipeline {

    agent none

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        DOCKER_REPO = 'tejasdocker12/vpa-prod'
        TEST_CONTAINER = "ci-test-${BUILD_NUMBER}"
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

                stage('Build and Unit Tests') {
                    steps {
                        sh '''
                            export MAVEN_OPTS="-Xms128m -Xmx384m"

                            mvn clean verify \
                            -Dtest='!DeploymentUITest'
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

                stage('Build Docker Image') {
                    steps {
                        sh '''
                            docker build \
                            -t "$DOCKER_REPO:$BUILD_NUMBER" .
                        '''
                    }
                }

                stage('Start Temporary Test Container') {
                    steps {
                        sh '''
                            docker rm -f "$TEST_CONTAINER" 2>/dev/null || true

                            docker run -d \
                            --name "$TEST_CONTAINER" \
                            -p 127.0.0.1::80 \
                            "$DOCKER_REPO:$BUILD_NUMBER"

                            TEST_PORT=$(docker port "$TEST_CONTAINER" 80/tcp | head -n 1 | awk -F: '{print $NF}')

                            echo "$TEST_PORT" > test-port.txt

                            echo "Temporary test port: $TEST_PORT"
                        '''
                    }
                }

                stage('Application Health Check') {
                    steps {
                        sh '''
                            TEST_PORT=$(cat test-port.txt)

                            echo "Waiting for application..."

                            for i in $(seq 1 20); do

                                if curl -fsS \
                                "http://127.0.0.1:$TEST_PORT/api/status"; then

                                    echo "Application is healthy"
                                    exit 0
                                fi

                                sleep 3
                            done

                            echo "Application health check failed"

                            docker logs "$TEST_CONTAINER"

                            exit 1
                        '''
                    }
                }

                stage('Selenium UI Tests') {
                    steps {
                        sh '''
                            export MAVEN_OPTS="-Xms128m -Xmx384m"

                            TEST_PORT=$(cat test-port.txt)

                            mvn test \
                            -Dtest=com.example.jenkinsselenium.DeploymentUITest \
                            -Dapp.url="http://127.0.0.1:$TEST_PORT"
                        '''
                    }
                }

                stage('Remove Test Container') {
                    steps {
                        sh '''
                            docker rm -f "$TEST_CONTAINER" || true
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

                                echo "$DOCKER_PASS" | docker login \
                                -u "$DOCKER_USER" \
                                --password-stdin

                                docker push "$DOCKER_REPO:$BUILD_NUMBER"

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

                            def digest = sh(
                                script: """
                                    docker image inspect \
                                    --format='{{index .RepoDigests 0}}' \
                                    '${image}'
                                """,
                                returnStdout: true
                            ).trim()

                            echo """
                            ==========================================

                            CI PIPELINE SUCCESSFUL

                            Unit Tests       : PASSED
                            SonarCloud       : PASSED
                            Quality Gate     : PASSED
                            Health Check     : PASSED
                            Selenium Tests   : PASSED

                            TESTED DOCKER IMAGE:

                            ${image}

                            IMAGE DIGEST:

                            ${digest}

                            Use this image in your deployment pipeline.

                            ==========================================
                            """

                            currentBuild.description = "Tested image: ${image}"
                        }
                    }
                }
            }

            post {
                always {
                    sh '''
                        docker rm -f "$TEST_CONTAINER" 2>/dev/null || true
                    '''
                }
            }
        }
    }

    post {

        success {
            echo 'CI completed successfully. Image is ready for deployment.'
        }

        failure {
            echo 'CI failed. No image from this run should be deployed.'
        }

        always {
            echo "Build Number: ${env.BUILD_NUMBER}"
        }
    }
}