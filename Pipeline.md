## Preparation
Install maven, junit and git plugins inside Jenkins container. In tools add Maven with name *maven*

### 1 Generate sonarqube security token
1. Go to *My Account -> Security*
2. Under *Generate Tokens*, enter a token name (e.g., jenkins-token), choose *Global Analysis Token*, and click *Generate*.
3. Copy and save the token

### 2 Install and Configure SonarQube Plugins in Jenkins
1. Install SonarQube Scanner Plugin in Jenkins
2. Add credentials:
+ Go to *Manage Jenkins* -> *Credentials* -> *System* -> *Global credentials* -> *Add Credentials*
+ Select *Secret text*
+ Paste your secret value copied before from the sonarqube
+ Add ID (e.g., sonarqube-token)

### 3 Configure SonarQube Server
1. Go to *Manage Jenkins* -> *System*
2. Scroll down to *SonarQube Servers* and click *Add SonarQube*
3. Paste the name, URL (http://sonarqube:9000), select token

### 4 Configure SonarQube Webhook for Quality Gates
1. In SonarQube, go to *Administration* -> *Configuration* -> *Webhooks*
2. Click *Create* and enter:
+ Name: Jenkins Webhook
+ http://jenkins-own:8080/sonarqube-webhook/

### 5 Setup SonarQube Server base URL
1. In Sonar go to *Administration* -> *Configuration* -> *General Settings*
2. Update the Server base URL to include the protocol http://localhost:9000
3. Click save


## Pipeline script
```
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
```

### Pipeline with PostgreSQL connected via socket
```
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
        stage('Setup DB') {
            steps {
                sh '''
                    # Clean up any leftover container from previous runs
                    docker rm -f postgres-test || true

                    # Start PostgreSQL and expose port 5433 to host
                    docker run -d \
                      --name postgres-test \
                      -p 5433:5432 \
                      -e POSTGRES_DB=mydb \
                      -e POSTGRES_USER=postgres \
                      -e POSTGRES_PASSWORD=postgres \
                      postgres:16

                    # Wait until PostgreSQL is fully initialized
                    until docker exec postgres-test pg_isready -U postgres; do
                      echo "Waiting for PostgreSQL..."
                      sleep 1
                    done
                '''
            }
        }
        stage('Build') {
            steps { 
                sh 'mvn clean compile' 
            }
        }
        stage('Test') {
            steps {
                sh '''
                    DB_IP=$(docker inspect -f '{{range .NetworkSettings.Networks}}{{.IPAddress}}{{end}}' postgres-test)
                    echo "PostgreSQL IP Address: ${DB_IP}"

                    mvn test \
                      -Dspring.datasource.url=jdbc:postgresql://${DB_IP}:5432/mydb \
                      -Dspring.datasource.username=postgres \
                      -Dspring.datasource.password=postgres \
                '''
            }
        }
        stage('SonarQube Analysis') {
            environment {
                SONAR_HOST = 'http://sonarqube:9000'
                SONAR_AUTH_TOKEN = credentials('sonarqube-token')
            }
            steps {
                // Name configured under Manage Jenkins -> System -> SonarQube servers
                withSonarQubeEnv('sonarqube') {
                    sh '''mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar \
                    -Dsonar.projectKey=my-app-key \
                    -Dsonar.host.url=$SONAR_HOST \
                    -Dsonar.login=$SONAR_AUTH_TOKEN'''
                }
            }
        }
        stage("Quality Gate Check") {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
    }
    post {
        always {
            junit 'target/surefire-reports/*.xml'
            
            sh 'docker rm -f postgres-test || true'
        }
    }
}
```