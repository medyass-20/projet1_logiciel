FROM jenkins/jenkins:lts-jdk21
RUN jenkins-plugin-cli --plugins workflow-aggregator git pipeline-stage-view junit coverage github-branch-source docker-workflow sonar pipeline-input-step credentials-binding
