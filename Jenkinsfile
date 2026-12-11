pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
               echo "Checkout stage"
            }
        }

        // stage('Build') {
        //     steps {
        //         echo 'Building the application...'
                
        //     }
        // }

        // stage('Test') {
        //     steps {
        //         echo 'Running tests...'
        //     }
        // }
    }

    post {
        success {
            echo 'Pipeline succeeded!'
        }
        failure {
            echo 'Pipeline failed!'
        }
    }
}