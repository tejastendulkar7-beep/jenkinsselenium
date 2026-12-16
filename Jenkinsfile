pipeline {

    agent {
        label 'Jenkins-Agent'
    }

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

        stage('Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/tejastendulkar7-beep/jenkinsselenium.git'
            }
        }

        stage('Build') {
            steps {
                sh '''
                    set -e
                    mvn clean package -DskipTests
                '''
            }
        }

        stage('SonarCloud Analysis') {
            steps {
                withSonarQubeEnv('SonarCLoud') {
                    sh '''
                        set -e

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
                    set -e

                    docker build \
                        -t "$DOCKER_REPO:$BUILD_NUMBER" .
                '''
            }
        }

        stage('Start Test Container') {
            steps {
                sh '''
                    set -e

                    docker rm -f "$TEST_CONTAINER" 2>/dev/null || true

                    docker run -d \
                        --name "$TEST_CONTAINER" \
                        -p 127.0.0.1:8081:80 \
                        "$DOCKER_REPO:$BUILD_NUMBER"
                '''
            }
        }

        stage('Application Health Check') {
            steps {
                sh '''
                    set -e

                    echo "Waiting for application on port 8081..."

                    for i in $(seq 1 20); do
                        if curl -fsS http://127.0.0.1:8081/api/status; then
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
                    set -e

                    echo "Running Selenium tests..."

                    mvn test \
                        -Dtest=com.example.jenkinsselenium.DeploymentUITest
                '''
            }
        }

        stage('Remove Test Container') {
            steps {
                sh '''
                    docker rm -f "$TEST_CONTAINER" 2>/dev/null || true
                '''
            }
        }

        stage('Push Tested Image') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'docker-prod',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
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
                    def imageName = "${env.DOCKER_REPO}:${env.BUILD_NUMBER}"

                    echo "=========================================="
                    echo "CI PIPELINE SUCCESSFUL"
                    echo "=========================================="
                    echo "Maven Build       : PASSED"
                    echo "SonarCloud        : PASSED"
                    echo "Quality Gate      : PASSED"
                    echo "Docker Build      : PASSED"
                    echo "Health Check      : PASSED"
                    echo "Selenium UI Tests : PASSED"
                    echo "=========================================="
                    echo "TESTED DOCKER IMAGE:"
                    echo imageName
                    echo "=========================================="
                    echo "READY FOR CD DEPLOYMENT"

                    currentBuild.description = "Tested Image: ${imageName}"
                }
            }
        }
    }

    
}