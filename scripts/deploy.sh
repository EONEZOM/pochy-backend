#!/bin/bash

# 도커 ECR 로그인
echo "> login to ECR"
sudo docker login -u AWS -p $(aws ecr get-login-password --region ap-northeast-2) 538747156157.dkr.ecr.ap-northeast-2.amazonaws.com

# 도커 이미지 pull 받기
echo "> pull latest image"
sudo docker pull 538747156157.dkr.ecr.ap-northeast-2.amazonaws.com/eonezome/pouchy:latest

# 현재 실행 중인 이름이 pouchy 컨테이너 찾기 -> 실행 시 --name pouchy로 지정한 것
CURRENT_CONTAINER=$(docker ps -q --filter "name=pochy")

# 컨테이너 중단 및 삭제
if [ -n "$CURRENT_CONTAINER" ]; then
  echo "> stop & remove old container"
  sudo docker stop pouchy
  sudo docker rm pouchy
fi

# 새로운 컨테이너 실행
echo "> run new container"
sudo docker run -d -p 8080:8080 \
  --name pochy \
  --restart always \
  --env-file /home/ubuntu/.env \
  538747156157.dkr.ecr.ap-northeast-2.amazonaws.com/eonezome/pouchy:latest

# 안 쓰는 이미지 삭제
echo "> cleanup"
docker image prune -f