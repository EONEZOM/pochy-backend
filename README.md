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
* **핵심 가치**: 스크린샷과 AI를 활용한 뷰티 위시리스트 아카이빙 및 화장품 조합 관리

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
* **멀티파트 요청 처리**: Swagger 및 프론트엔드 통신 시 `application/octet-stream` 에러를 `WebMvcConfigurer` 설정을 통해 해결.
* **성능 최적화**: 커서 기반 무한 스크롤 도입으로 대용량 데이터 조회 성능 개선.

## 📂 프로젝트 구조 (Directory Structure)
```text
src/main/java/e_one_dot/backend
├── apiPayload        # 공통 예외 처리 및 API 응답 규격 관리
│   ├── exception     # 커스텀 예외 클래스
│   ├── handler       # 전역 예외 핸들러
│   └── response      # 공통 응답 DTO (ApiResponseDTO 등)
├── common            # 서비스 전반에 사용되는 공통 모듈
│   └── auth          # SecurityConfig, JWT 인증 및 인가 로직
├── config            # 외부 라이브러리 설정 (Swagger, QueryDSL 등)
├── controller        # API 엔드포인트 제어 (REST Controller)
├── domain            # 도메인 엔티티 및 핵심 데이터 모델
│   ├── entity        # JPA 엔티티 클래스
│   └── enums         # 공통 상수 정의 (Enum)
├── dto               # 계층 간 데이터 전송 객체 (Request/Response)
│   ├── feed, home, pouch, profile, wappen # 기능별 DTO 그룹
│   └── wishCosmetics # 위시 화장품 관련 DTO 및 커스텀 검증 로직
├── repository        # 데이터베이스 접근 계층
│   └── querydsl      # 복잡한 쿼리 처리를 위한 QueryDSL 인터페이스
└── service           # 비즈니스 로직 및 트랜잭션 관리
    ├── image         # 이미지 처리 관련 로직
    ├── oauth         # 소셜 로그인 연동 서비스
    └── s3            # AWS S3 파일 업로드 관련 로직
