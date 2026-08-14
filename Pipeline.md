## Preparation
Install maven, junit and git plugins inside Jenkins container. In tools add Maven with name *maven*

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

                    # Start PostgreSQL and expose port 5432 to host
                    docker run -d \
                      --name postgres-test \
                      -p 5432:5432 \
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
    }
    post {
        always {
            junit 'target/surefire-reports/*.xml'
            
            // Cleanup database container when job finishes
            sh 'docker rm -f postgres-test || true'
        }
    }
}
```