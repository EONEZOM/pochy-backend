#!/bin/bash

# 도커 ECR 로그인
echo "> login to ECR"
docker login -u AWS -p $(aws ecr get-login-password --region ap-northeast-2) 538747156157.dkr.ecr.ap-northeast-2.amazonaws.com

# 도커 이미지 pull 받기
echo "> pull latest image"
docker pull 538747156157.dkr.ecr.ap-northeast-2.amazonaws.com/eonezome/pouchy:latest

# 기존 pochy 컨테이너 삭제
echo "> stop & remove old container"
docker rm -f pochy || true

# 새로운 컨테이너 실행
echo "> run new container"
docker run -d -p 8080:8080 \
  --name pochy \
  --restart always \
  --env-file /home/ubuntu/.env \
  --e TZ=Asia/Seoul \
  538747156157.dkr.ecr.ap-northeast-2.amazonaws.com/eonezome/pouchy:latest

# 안 쓰는 이미지 삭제
echo "> cleanup"
docker image prune -f