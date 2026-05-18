# 🚀 POCHY
> 내 손안에 온라인 파우치

# ☁️ 팀원
  <table>
  <tr>
    <td align="center" width="25%">
      <a href="https://github.com/Lee-Yeonjoo">
        <img src="https://github.com/Lee-Yeonjoo.png" width="100%">
      </a>
    </td>
    <td align="center" width="25%">
      <a href="https://github.com/tjtjdfbf">
        <img src="https://github.com/tjtjdfbf.png" width="100%">
      </a>
    </td>
  </tr>
  <tr>
    <td align="center"><a href="https://github.com/Lee-Yeonjoo">이연주</a></td>
    <td align="center"><a href="https://github.com/tjtjdfbf">서성률</a></td>
  </tr>
</table>

## 📌 서비스 개요
* **타겟**: 사려고 하는 화장품을 한 눈에 보고 싶은 사람
* **핵심 가치**: 

## 🛠 기술 스택 (Tech Stack)
* **Language**: Java 17
* **Framework**: Spring Boot 3.5.13
* **Database**: MariaDB, Redis
* **Infrastructure**: AWS (EC2, S3), Docker
* **Tools**: Spring Security, JWT, Swagger, QueryDSL

## 🏗 시스템 아키텍처
<img width="1661" height="1087" alt="image" src="https://github.com/user-attachments/assets/192d5f88-6cb3-4c30-9540-4910a126abf1" />


## 🌟 주요 기능 (Key Features)
* **회원 관리**: JWT 기반 소셜 로그인 및 프로필 수정
* **위시리스트**: 상품 스캔 및 직접 등록 (Multipart/form-data 기반 이미지 업로드)
* **검색 및 필터링**: QueryDSL을 활용한 다조건 검색 (무한 스크롤 방식)

## 💡 주요 구현 및 트러블슈팅
> 프로젝트 중 가장 고민했던 부분이나 에러를 해결한 과정을 적으세요.
* **멀티파트 요청 처리**: Swagger 및 프론트엔드 통신 시 `application/octet-stream` 에러를 `WebMvcConfigurer` 설정을 통해 해결.
* **성능 최적화**: 커서 기반 무한 스크롤 도입으로 대용량 데이터 조회 성능 개선.

## 📂 프로젝트 구조 (Directory Structure)
`src/main/java/com/...` 
