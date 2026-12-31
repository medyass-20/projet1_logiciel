// Les deux branches vérifient le SHA sélectionné par le job Multibranch.
def verifierJdk(String version) {
    def image = version == '17' ? env.IMAGE_MAVEN_17 : env.IMAGE_MAVEN_21
    def home = version == '17' ? env.JDK17_HOME : env.JDK21_HOME
    ws("${env.WORKSPACE}-jdk${version}") {
        deleteDir()
        checkout scm
        sh 'test "$(git rev-parse HEAD)" = "$REVISION"'
        withEnv(["VERSION_ATTENDUE=${version}"]) {
            if (image?.trim()) {
                docker.image(image).inside {
                    verifierMaven()
                }
            } else if (home?.trim()) {
                withEnv(["JAVA_HOME=${home}", "PATH+JDK=${home}/bin"]) {
                    verifierMaven()
                }
            } else {
                error "Définir IMAGE_MAVEN_${version} ou JDK${version}_HOME sur l'agent"
            }
        }
        if (version == '17') {
            recordCoverage tools: [[parser: 'JACOCO', pattern: 'target/site/jacoco/jacoco.xml']],
                failOnError: true
            stash name: 'compilation17', includes: 'target/classes/**,target/test-classes/**,target/site/jacoco/jacoco.xml,target/reservations-1.0.0.jar'
        }
    }
}

def verifierMaven() {
    sh '''set -eu
        java -version
        mvn -version
        java -XshowSettings:properties -version 2>&1 | grep -F "java.specification.version = $VERSION_ATTENDUE"
        mvn -version | grep -F "Java version: $VERSION_ATTENDUE."
    '''
    try {
        sh 'mvn -B clean verify'
    } finally {
        junit testResults: 'target/surefire-reports/TEST-*.xml',
              checksName: "JUnit JDK ${env.VERSION_ATTENDUE}"
    }
}

pipeline {
    agent any
    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        skipStagesAfterUnstable()
    }
    parameters {
        booleanParam(name: 'SEQUENTIEL', defaultValue: false, description: 'Mesure de référence du TP 5')
        string(name: 'PORT_TP', defaultValue: '18081', description: 'Port local attribué au binôme')
    }
    stages {
        stage('Révision') {
            steps {
                deleteDir()
                checkout scm
                script { env.REVISION = sh(script: 'git rev-parse HEAD', returnStdout: true).trim() }
                echo "${env.JOB_NAME} #${env.BUILD_NUMBER} | SHA ${env.REVISION}"
            }
        }
        stage('Deux JDK') {
            steps {
                script {
                    def jobs = [
                        'Java 17': { stage('JUnit JDK 17') { verifierJdk('17') } },
                        'Java 21': { stage('JUnit JDK 21') { verifierJdk('21') } }
                    ]
                    long debut = System.currentTimeMillis()
                    if (params.SEQUENTIEL) {
                        jobs['Java 17'].call()
                        jobs['Java 21'].call()
                    } else {
                        parallel jobs
                    }
                    echo "Durée des deux JDK en ms : ${System.currentTimeMillis() - debut}, SEQUENTIEL=${params.SEQUENTIEL}"
                }
            }
        }
        stage('Résultats Java 17') {
            steps {
                unstash 'compilation17'
                sh 'test -s target/site/jacoco/jacoco.xml && test -d target/classes'
            }
        }
        stage('Analyse SonarQube') {
            when { allOf { branch 'main'; not { changeRequest() }; expression { env.SONAR_INSTALLATION?.trim() } } }
            steps {
                withSonarQubeEnv("${env.SONAR_INSTALLATION}") {
                    sh '''mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:4.0.0.4121:sonar \\
                        -Dsonar.projectKey=reservations-code212 \\
                        -Dsonar.projectVersion=1.1.0 \\
                        -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml'''
                }
            }
        }
        stage('Quality Gate') {
            when { allOf { branch 'main'; not { changeRequest() }; expression { env.SONAR_INSTALLATION?.trim() } } }
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
        stage('Archivage') {
            steps {
                sh 'sha256sum target/reservations-1.0.0.jar | tee target/reservations-1.0.0.jar.sha256'
                archiveArtifacts artifacts: 'target/reservations-1.0.0.jar*', fingerprint: true
                stash name: 'livraison', includes: 'target/reservations-1.0.0.jar*,ci/valider-jar.sh'
            }
        }
        stage('Approbation') {
            when {
                beforeInput true
                allOf { branch 'main'; not { changeRequest() } }
            }
            options { timeout(time: 5, unit: 'MINUTES') }
            input {
                id 'promotion'
                message 'Valider le lancement local du JAR archivé ?'
                ok 'Promouvoir'
            }
            steps { echo 'Approbation reçue' }
        }
        stage('Validation locale') {
            when { allOf { branch 'main'; not { changeRequest() } } }
            steps {
                dir('validation') {
                    deleteDir()
                    unstash 'livraison'
                    sh 'sh ci/valider-jar.sh "$PORT_TP"'
                }
            }
        }
    }
}
