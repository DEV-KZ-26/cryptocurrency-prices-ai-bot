# Open AI Chat bot for Latoken

## Requirements:

- Windows 11 x64
- JDK 17
- Maven (build)
- Redis

## Maven
Download maven https://maven.apache.org/download.cgi and provide bin folder to PATH env var.

## Start redis Docker container:

Download Docker Desktop https://www.docker.com/products/docker-desktop/ and install it.

#### docker compose file:
```
version: '3.8'
services:
  redis:
    image: redis/redis-stack:latest
    ports:
      - "6379:6379"
      - "8001:8001"
```
run command: docker compose up -d

## Clone project from Github repository:
git clone https://github.com/Zhassulan/latokenchatbot.git

## Build application:
>mvn clean package

it will generate \project\target\charbot.jar file

## Run command:
>java -jar .\chatbot.jar -DOPENAIAPIKEY=YOUR_KEY -DCRYPTOPANICAPIKEY=YOUR_KEY

Then follow by URL http://localhost:8080/
