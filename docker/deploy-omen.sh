#!/bin/bash

# --- Configuration ---
SERVER_IP="192.168.0.111"
SERVER_USER="susui"
APP_NAME="coolleaf-app"
REMOTE_DIR="C:/Share/$APP_NAME"

JAR_PATH="build/libs/CoolLeaf-0.0.1-SNAPSHOT.jar"
# shellcheck disable=SC2034
DOCKER_DIR="."

echo "0: Cleaning and building the application..."
cd ..
./gradlew clean bootJar

#echo "Ensure remote directory exists..."
#ssh $SERVER_USER@$SERVER_IP "powershell -Command \"if (!(Test-Path '$REMOTE_DIR')) { New-Item -ItemType Directory -Path '$REMOTE_DIR' }\""

echo "Transfer files to the server..."
scp "$JAR_PATH" "docker/.env" "docker/Dockerfile" "docker/docker-compose.omen.yml" "docker/nginx.conf" "docker/elk/filebeat.yml" $SERVER_USER@$SERVER_IP:"$REMOTE_DIR/"

if [ $? -ne 0 ]; then
    echo "Transfer failed! Please check if the local files exist."
    exit 1
fi

echo "Deploy remotely via Docker Compose..."
ssh "$SERVER_USER@$SERVER_IP" "Set-Location -Path '$REMOTE_DIR'; docker compose -f docker-compose.omen.yml up -d --build"