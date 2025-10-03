FROM jenkins/jenkins:lts

USER root

# Docker CLI for Jenkins
RUN apt-get update && apt-get install -y docker.io && rm -rf /var/lib/apt/lists/*

USER jenkins