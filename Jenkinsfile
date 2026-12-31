pipeline {
    agent any

    tools {
        jdk 'JDK21'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timestamps()
    }

    environment {
        DB_PASSWORD = credentials('db-password')
        SONAR_HOST_URL = 'http://localhost:9000'
        IMAGE_REPO = 'yaybz2011/mejrimohamedyassine_gestionprojets'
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
            post {
                always {
                    junit testResults: 'backend/target/surefire-reports/*.xml',
                          allowEmptyResults: true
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

        stage('SonarQube and Quality Gate') {
            steps {
                dir('backend') {
                    withCredentials([
                        string(credentialsId: 'sonar-token',
                               variable: 'SONAR_TOKEN')
                    ]) {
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
        }

        stage('Archive JAR') {
            steps {
                archiveArtifacts artifacts: 'backend/target/*.jar',
                                 fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh 'docker build -t "$IMAGE_REPO:$BUILD_NUMBER" backend/'
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_TOKEN'
                    )
                ]) {
                    sh '''
                    set +x
                    export DOCKER_CONFIG=$(mktemp -d)
                    trap 'rm -rf "$DOCKER_CONFIG"' EXIT
                    printf '%s' "$DOCKER_TOKEN" | docker login -u "$DOCKER_USER" --password-stdin
                    docker push "$IMAGE_REPO:$BUILD_NUMBER"
                    docker logout
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'CI/CD Pipeline SUCCESS'
        }

        failure {
            echo 'CI/CD Pipeline FAILURE'
        }
    }
}
