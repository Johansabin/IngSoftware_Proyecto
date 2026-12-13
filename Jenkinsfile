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
            name: 'RUN_FUNCTIONAL_TESTS',
            defaultValue: true,
            description: 'Ejecutar pruebas funcionales Selenium contra el SPA en Chromium headless'
        )
        booleanParam(
            name: 'RUN_API_TESTS',
            defaultValue: false,
            description: 'Ejecutar pruebas de API BDD con Newman/Postman contra el servidor Spring Boot'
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
                sh 'mvn -v | head -n 1 && java -version 2>&1 | head -n 1'
            }
        }

        stage('Compile') {
            steps {
                sh 'mvn -B clean test-compile'
            }
        }

        stage('Unit Tests') {
            steps {
                sh 'mvn -B test -DexcludedGroups=functional'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Coverage Report') {
            steps {
                sh 'mvn -B jacoco:report'
                sh 'test -f target/site/jacoco/jacoco.xml'
            }
        }

        stage('Build Executable JAR') {
            steps {
                sh 'mvn -B package -DskipTests'
            }
        }

        stage('Static Analysis (SonarQube)') {
            steps {
                script {
                    try {
                        withCredentials([string(credentialsId: 'sonar-token',
                                                variable: 'SONAR_TOKEN')]) {
                            sh 'mvn -B sonar:sonar -Dsonar.token=${SONAR_TOKEN}'
                        }
                    } catch (err) {
                        currentBuild.result = 'FAILURE'
                        error("Fallo en el analisis de SonarQube: ${err.message}")
                    }
                }
            }
        }

        stage('Functional Tests (Selenium)') {
            when {
                expression { params.RUN_FUNCTIONAL_TESTS }
            }
            steps {
                sh 'mvn -B test -Dgroups=functional'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*SeleniumTest.xml', allowEmptyResults: true
                }
            }
        }

        stage('Start Application') {
            when {
                expression { params.RUN_API_TESTS || params.RUN_PERFORMANCE_TESTS || params.RUN_SECURITY_TESTS }
            }
            steps {
                sh '''#!/usr/bin/env bash
                set -euo pipefail

                JAR_FILE=$(ls target/menteencasa-*.jar | grep -v '\\.original$' | head -n 1)
                mkdir -p target/runtime
                nohup java -jar "$JAR_FILE" --server.port=8080 > target/runtime/app.log 2>&1 &
                echo $! > target/runtime/app.pid

                for i in $(seq 1 30); do
                    if curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/v1/notificaciones | grep -qE "^[234][0-9]{2}$"; then
                        echo "[Start Application] Servidor Spring Boot listo en http://localhost:8080"
                        exit 0
                    fi
                    sleep 1
                done

                echo "[Start Application] La aplicacion no respondio en 30s:"
                tail -n 40 target/runtime/app.log || true
                exit 1
                '''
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

                if command -v newman >/dev/null 2>&1; then
                    NEWMAN_CMD="newman"
                elif command -v npx >/dev/null 2>&1; then
                    NEWMAN_CMD="npx --yes newman"
                else
                    echo "[API Tests] Instala newman o Node.js/npx en el agente para ejecutar esta etapa."
                    exit 1
                fi

                mkdir -p target/newman-reports
                if [ -f "$ENVIRONMENT" ]; then
                    $NEWMAN_CMD run "$COLLECTION" -e "$ENVIRONMENT" --reporters cli,junit --reporter-junit-export target/newman-reports/api-results.xml
                else
                    $NEWMAN_CMD run "$COLLECTION" --reporters cli,junit --reporter-junit-export target/newman-reports/api-results.xml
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
                    echo "[Performance] jmeter no esta instalado en el agente."
                    exit 1
                fi

                JMX_FILE="tests-automatizados/bc1-autenticacion-jmeter.jmx"
                if [ -f "performance-tests/MenteEnCasa_Performance.jmx" ]; then
                    JMX_FILE="performance-tests/MenteEnCasa_Performance.jmx"
                fi

                mkdir -p target/jmeter-reports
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
                    echo "[Security] zap-baseline.py no esta instalado en el agente."
                    exit 1
                fi

                mkdir -p target/zap-reports
                zap-baseline.py -t http://localhost:8080 -r target/zap-reports/zap-baseline.html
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
        always {
            sh '''
            if [ -f target/runtime/app.pid ]; then
                kill "$(cat target/runtime/app.pid)" 2>/dev/null || true
                rm -f target/runtime/app.pid
            fi
            '''
        }
        success {
            echo "Pipeline completado en verde para commit ${env.SHORT_COMMIT}."
        }
        failure {
            echo "Pipeline fallido en commit ${env.SHORT_COMMIT}. Revisa la etapa fallida en Stage View."
        }
    }
}
