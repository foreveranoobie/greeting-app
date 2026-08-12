## Preparation
Install maven, junit and git plugins inside Jenkins container. In tools add Maven with name *maven*

## Pipeline script
pipeline {
    agent any
    triggers {
        pollSCM('*/1 * * * *')
    }
    tools {
        maven 'maven'
    }
    stages {
        stage('Checkout') {
            steps {
                git url: 'file:///workspace/greeting-app', branch: 'main'
            }
        }
        stage('Build') {
            steps { sh 'mvn clean compile' }
        }
        stage('Test') {
            steps { sh 'mvn test' }
        }
    }
    post {
        always {
            junit 'target/surefire-reports/*.xml'
        }
    }
}