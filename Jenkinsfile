pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 15, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
                script {
                    env.SHORT_COMMIT = sh(
                        returnStdout: true,
                        script: 'git rev-parse --short HEAD'
                    ).trim()
                    currentBuild.description = "commit ${env.SHORT_COMMIT} · build #${env.BUILD_NUMBER}"
                }
            }
        }

        stage('Verify Environment') {
            steps {
                // Verifica que el agente cuente con Maven y JDK 21 antes de iniciar el build
                sh 'mvn -v | head -n 1 && java -version 2>&1 | head -n 1'
            }
        }

        stage('Compile') {
            steps {
                // Limpia target/ y compila codigo fuente y clases de prueba sin ejecutar tests
                sh 'mvn -B clean test-compile'
            }
        }

        stage('Unit Tests') {
            steps {
                // Ejecuta exclusivamente las pruebas unitarias (JUnit 5 + Mockito)
                sh 'mvn -B test'
            }
            post {
                always {
                    // Publica los resultados de JUnit asociados directamente a esta fase
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Coverage Report') {
            steps {
                // Genera y verifica el reporte XML de cobertura JaCoCo para SonarQube
                sh 'mvn -B jacoco:report'
                sh 'test -f target/site/jacoco/jacoco.xml'
            }
        }

        stage('Package') {
            steps {
                // Empaqueta el JAR ejecutable de Spring Boot sin repetir pruebas unitarias
                sh 'mvn -B package -DskipTests'
            }
        }

        stage('Archive Artifact') {
            steps {
                // Archiva el JAR ejecutable antes de Sonar para conservarlo aunque falle el analisis
                archiveArtifacts artifacts: 'target/menteencasa*.jar',
                                 excludes: '**/*.original',
                                 fingerprint: true,
                                 allowEmptyArchive: false
            }
        }

        stage('Static Analysis (SonarQube)') {
            steps {
                script {
                    try {
                        withCredentials([string(credentialsId: 'sonar-token',
                                                variable: 'SONAR_TOKEN')]) {
                            // Comillas simples para evitar que Groovy interpole o exponga el token
                            sh 'mvn -B sonar:sonar -Dsonar.token=${SONAR_TOKEN}'
                        }
                    } catch (err) {
                        currentBuild.result = 'FAILURE'
                        error("Fallo en el analisis de SonarQube (la compilacion y los tests si pasaron): ${err.message}")
                    }
                }
            }
        }
    }

    post {
        success {
            echo "Pipeline completado en verde para commit ${env.SHORT_COMMIT}."
        }
        failure {
            echo "Pipeline fallido en commit ${env.SHORT_COMMIT}. Revisa la fase fallida en Stage View."
        }
    }
}
