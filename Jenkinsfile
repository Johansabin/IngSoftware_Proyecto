pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 20, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    parameters {
        booleanParam(
            name: 'RUN_API_TESTS',
            defaultValue: true,
            description: 'Ejecutar pruebas de API BDD con Newman/Postman contra el JAR empaquetado'
        )
        booleanParam(
            name: 'RUN_PERFORMANCE_TESTS',
            defaultValue: false,
            description: 'Ejecutar pruebas de rendimiento con JMeter (requiere jmeter en el agente)'
        )
        booleanParam(
            name: 'RUN_SECURITY_TESTS',
            defaultValue: false,
            description: 'Ejecutar escaneo baseline con OWASP ZAP (requiere zap-baseline.py en el agente)'
        )
    }

    triggers {
        // Respaldo automatico ante nuevos commits cuando no se usa webhook directo de GitHub
        pollSCM('H/5 * * * *')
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
                // Ejecuta exclusivamente las pruebas unitarias y de controladores (JUnit 5 + Mockito)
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

        stage('API Tests (Postman / Newman)') {
            when {
                expression { params.RUN_API_TESTS }
            }
            steps {
                sh '''#!/usr/bin/env bash
                set -euo pipefail

                COLLECTION="postman/MenteEnCasa-APIs-BDD.postman_collection.json"
                ENVIRONMENT="postman/MenteEnCasa-Local.postman_environment.json"

                if [ ! -f "$COLLECTION" ]; then
                    echo "[API Tests] Coleccion Postman no encontrada ($COLLECTION). Etapa omitida."
                    exit 0
                fi

                if command -v newman >/dev/null 2>&1; then
                    NEWMAN_CMD="newman"
                elif command -v npx >/dev/null 2>&1; then
                    NEWMAN_CMD="npx --yes newman"
                else
                    echo "[API Tests] Ni newman ni npx estan disponibles en el agente. Instala Node.js/newman para ejecutar esta etapa."
                    exit 0
                fi

                JAR_FILE=$(ls target/menteencasa-*.jar | grep -v '\\.original$' | head -n 1)
                mkdir -p target/newman-reports

                java -jar "$JAR_FILE" --server.port=8080 > target/newman-reports/app.log 2>&1 &
                APP_PID=$!
                trap 'kill "$APP_PID" 2>/dev/null || true' EXIT

                echo "[API Tests] Esperando arranque de Spring Boot en http://localhost:8080 ..."
                READY=0
                for i in $(seq 1 30); do
                    if curl -sf http://localhost:8080/api/v1/notificaciones >/dev/null 2>&1 || \
                       curl -sf http://localhost:8080/api/v1/recomendaciones >/dev/null 2>&1 || \
                       curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/ | grep -qE "^[234][0-9]{2}$"; then
                        READY=1
                        break
                    fi
                    sleep 1
                done

                if [ "$READY" -ne 1 ]; then
                    echo "[API Tests] La aplicacion no respondio en 30s. Log:"
                    tail -n 50 target/newman-reports/app.log || true
                    exit 1
                fi

                if [ -f "$ENVIRONMENT" ]; then
                    $NEWMAN_CMD run "$COLLECTION" -e "$ENVIRONMENT" --reporters cli,junit --reporter-junit-export target/newman-reports/api-results.xml || true
                else
                    $NEWMAN_CMD run "$COLLECTION" --reporters cli,junit --reporter-junit-export target/newman-reports/api-results.xml || true
                fi
                '''
            }
            post {
                always {
                    junit testResults: 'target/newman-reports/*.xml', allowEmptyResults: true
                    archiveArtifacts artifacts: 'target/newman-reports/**', allowEmptyArchive: true
                }
            }
        }

        stage('Performance Tests (JMeter)') {
            when {
                expression { params.RUN_PERFORMANCE_TESTS }
            }
            steps {
                sh '''#!/usr/bin/env bash
                set -euo pipefail

                if ! command -v jmeter >/dev/null 2>&1; then
                    echo "[Performance] jmeter no esta instalado en el agente. Etapa omitida."
                    exit 0
                fi

                JMX_FILE=""
                if [ -f "performance-tests/MenteEnCasa_Performance.jmx" ]; then
                    JMX_FILE="performance-tests/MenteEnCasa_Performance.jmx"
                elif [ -f "tests-automatizados/bc1-autenticacion-jmeter.jmx" ]; then
                    JMX_FILE="tests-automatizados/bc1-autenticacion-jmeter.jmx"
                else
                    echo "[Performance] No se encontro ningun plan .jmx en el repositorio."
                    exit 0
                fi

                JAR_FILE=$(ls target/menteencasa-*.jar | grep -v '\\.original$' | head -n 1)
                mkdir -p target/jmeter-reports

                java -jar "$JAR_FILE" --server.port=8080 > target/jmeter-reports/app.log 2>&1 &
                APP_PID=$!
                trap 'kill "$APP_PID" 2>/dev/null || true' EXIT

                sleep 8
                jmeter -n -t "$JMX_FILE" -l target/jmeter-reports/results.jtl -e -o target/jmeter-reports/html
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'target/jmeter-reports/**', allowEmptyArchive: true
                }
            }
        }

        stage('Security Tests (OWASP ZAP)') {
            when {
                expression { params.RUN_SECURITY_TESTS }
            }
            steps {
                sh '''#!/usr/bin/env bash
                set -euo pipefail

                if ! command -v zap-baseline.py >/dev/null 2>&1; then
                    echo "[Security] zap-baseline.py no esta instalado en el agente. Etapa omitida."
                    exit 0
                fi

                JAR_FILE=$(ls target/menteencasa-*.jar | grep -v '\\.original$' | head -n 1)
                mkdir -p target/zap-reports

                java -jar "$JAR_FILE" --server.port=8080 > target/zap-reports/app.log 2>&1 &
                APP_PID=$!
                trap 'kill "$APP_PID" 2>/dev/null || true' EXIT

                sleep 8
                zap-baseline.py -t http://localhost:8080 -r target/zap-reports/zap-baseline.html || true
                '''
            }
            post {
                always {
                    archiveArtifacts artifacts: 'target/zap-reports/**', allowEmptyArchive: true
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
