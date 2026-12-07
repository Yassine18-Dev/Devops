
pipeline {
    agent any

    tools {
        jdk 'JDK21'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
    }

    environment {
        DB_PASSWORD = credentials('db-password')
        SONAR_TOKEN = credentials('sonar-token')
        SONAR_HOST_URL = 'http://localhost:9000'
    }

    stages {

        stage('Git Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Maven Clean') {
            steps {
                dir('backend') {
                    sh 'chmod +x mvnw'
                    sh './mvnw clean'
                }
            }
        }

        stage('Maven Compile') {
            steps {
                dir('backend') {
                    sh './mvnw compile'
                }
            }
        }

        stage('Maven Test') {
            steps {
                dir('backend') {
                    sh './mvnw test'
                }
            }
        }

        stage('Maven Package') {
            steps {
                dir('backend') {
                    sh './mvnw package'
                }
            }
        }

        stage('Maven Install') {
            steps {
                dir('backend') {
                    sh './mvnw install'
                }
            }
        }

        stage('SonarQube Analysis and Quality Gate') {
            steps {
                dir('backend') {
                    sh '''
                    ./mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
                    -Dsonar.projectKey=gestion-projets \
                    -Dsonar.host.url=$SONAR_HOST_URL \
                    -Dsonar.qualitygate.wait=true \
                    -Dsonar.qualitygate.timeout=300
                    '''
                }
            }
        }

        stage('Archive JAR') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar',
                                 fingerprint: true
            }
        }
    }

    post {
        always {
            junit testResults: 'backend/target/surefire-reports/*.xml',
                  allowEmptyResults: true
        }

        success {
            echo 'Pipeline SUCCESS'
        }

        failure {
            echo 'Pipeline FAILURE'
        }
    }
}

