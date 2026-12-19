# gateway-server

보안 게이트웨이(gateway)와 관리자 API(admin-api)를 담은 Spring Boot 멀티 모듈 레포입니다.

| 모듈 | 하는 일 | 포트 |
| --- | --- | --- |
| gateway | 사용자 채팅 요청을 받아 탐지, 토큰화, 외부 LLM 호출, 스트리밍 복원 | 8080 |
| admin-api | 관리자 앱이 쓰는 정책, 사전, 기밀 문서 관리 API | 8081 |
| common | 두 모듈이 같이 쓰는 타입과 Flyway 마이그레이션 (혼자 실행하지 않음) | - |

## 필요한 것

- JDK 21: 환경 변수 `JAVA_HOME`이 JDK 21 폴더를 가리켜야 합니다.
  - 확인(PowerShell): `& "$env:JAVA_HOME\bin\java" -version`
  - `java -version`이 다른 버전으로 나와도 Gradle은 `JAVA_HOME`을 씁니다.
- Docker Desktop: 로컬 DB(infra)와 테스트(Testcontainers)에 필요합니다.
- [infra](https://github.com/TUK-Capstone2027/infra) 레포: 로컬 PostgreSQL과 Redis를 띄웁니다.

## 처음 한 번

1. infra 폴더에서 로컬 DB를 띄웁니다 (자세한 내용은 infra README).

   ```powershell
   docker compose up -d --wait
   ```

2. 이 레포 루트에서 환경 변수 파일을 만듭니다. 로컬에서는 값을 바꾸지 않아도 됩니다.

   ```powershell
   cp .env.example .env
   ```

## 빌드와 테스트

```powershell
.\gradlew build
```

- 테스트는 Testcontainers로 DB를 직접 띄웁니다. Docker Desktop만 켜져 있으면 되고 infra는 꺼져 있어도 됩니다.
- Git Bash에서는 `./gradlew build`로 실행합니다.

## 실행

터미널을 두 개 열고 각각 실행합니다.

```powershell
.\gradlew :gateway:bootRun
.\gradlew :admin-api:bootRun
```

IntelliJ에서는 `GatewayServerApplication`, `AdminApiApplication`을 실행해도 됩니다.

## 확인할 주소

| 주소 | 내용 |
| --- | --- |
| <http://localhost:8080/actuator/health> | gateway 상태, `{"status":"UP"}`이면 정상 |
| <http://localhost:8081/actuator/health> | admin-api 상태 |
| <http://localhost:8080/swagger-ui.html> | gateway API 문서 |
| <http://localhost:8081/swagger-ui.html> | admin-api API 문서 |

health가 `DOWN`이면 DB나 Redis에 연결하지 못한 것입니다. infra가 떠 있는지 확인합니다.

## 설정

| 파일 | 내용 |
| --- | --- |
| `application.yml` | 공통 설정 (가상 스레드, JPA, actuator 등) |
| `application-local.yml` | 로컬 기본값 (infra 접속 정보), 따로 지정하지 않으면 local 프로필로 실행 |
| `.env` (레포 루트) | 내 PC 전용 값, Git에 올리지 않음 |

| 변수 | 기본값 | 설명 |
| --- | --- | --- |
| `GATEWAY_PORT`, `ADMIN_API_PORT` | `8080`, `8081` | 서버 포트 |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | infra 기본값 | 팀 공유 DB(Neon)를 쓸 때만 지정 |
| `REDIS_HOST`, `REDIS_PORT` | `localhost`, `6379` | Redis 주소 |
| `DETECTION_ENGINE_URL` | `http://localhost:8000` | 탐지 엔진 주소 |
| `LLM_PROVIDER`, `LLM_API_KEY`, `LLM_MODEL` | `gemini`, 없음, 없음 | 외부 LLM |

- 외부 LLM API 키는 이 레포의 `.env`에만 둡니다. 프론트엔드 레포에는 두지 않습니다.
- `.env`에서 주석을 풀었는데 값을 비워 두면 빈 값이 들어가서 기본값이 적용되지 않습니다. 쓰지 않는 변수는 주석으로 둡니다.

## DB 마이그레이션

- Flyway 파일은 `common/src/main/resources/db/migration`에 `V1__설명.sql` 형식으로 둡니다.
- gateway가 시작할 때 실행합니다. admin-api는 실행하지 않습니다.
- JPA는 테이블을 만들지 않고 엔티티와 맞는지 검사만 합니다 (`ddl-auto: validate`).

## 패키지 구조

gateway (`com.tukcapstone.s1_4.gateway`)

| 패키지 | 역할 |
| --- | --- |
| `chat` | 채팅 요청 받는 API |
| `token` | 민감정보를 가명 토큰으로 바꾸고 원래 값으로 복원 |
| `llm` | 외부 LLM 호출 |
| `detect` | 탐지 엔진 호출과 정규식, 사전 탐지 |
| `stream` | SSE 스트리밍 응답 |
| `policy` | 탐지 결과로 위험도 판정 |
| `log` | 탐지와 처리 기록 |

common (`com.tukcapstone.s1_4.common.detection`)

| 타입 | 내용 |
| --- | --- |
| `DetectionType` | 탐지 유형 코드와 토큰 라벨 (예: `PERSON`, `이름`) |
| `DetectionSource` | 찾은 단계 (`REGEX`, `DICTIONARY`, `NER`, `RAG`) |
| `DetectionSpan` | 탐지 구간 (type, start, end, text, score, source) |

## 문제가 생기면

| 증상 | 원인과 해결 |
| --- | --- |
| `Port 8080 was already in use` | 다른 프로그램이 포트를 쓰고 있습니다. 그 프로그램을 끄거나 `.env`에 `GATEWAY_PORT=8090`처럼 넣습니다 |
| `Connection to localhost:5432 refused` | infra가 꺼져 있습니다. infra에서 `docker compose up -d --wait` |
| 테스트에서 `Could not find a valid Docker environment` | Docker Desktop이 꺼져 있습니다 |
| `Cannot find a Java installation ... languageVersion=21` | JDK 21을 설치하고 `JAVA_HOME`을 확인합니다 |
