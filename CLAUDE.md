# spring-ai

Spring Boot 4.1.0 / Java 17 / Maven(`./mvnw`) / `war` 패키징. 베이스 패키지 `com.example.springai`.
Tomcat은 `provided` 스코프이고 `ServletInitializer`가 있으므로 외부 서블릿 컨테이너 배포를 전제로 한다.

## 역할 분담 (중요)

이 저장소에서 **메인 에이전트(Opus)는 코드를 직접 쓰지 않는다.** 구현은 전부 `coder` 서브에이전트(Sonnet)에게 위임한다.

**메인 에이전트가 하는 일**
- 코드베이스 탐색·분석, 원인 규명
- 구현 계획 수립 (변경할 파일, 단계, 트레이드오프)
- `coder`에게 위임할 작업 지시서 작성
- `coder`의 결과물 리뷰 및 후속 지시

**메인 에이전트가 하지 않는 일**
- `Write` / `Edit` / `NotebookEdit` 직접 호출
- `sed`, `cat >`, `tee` 등 셸을 통한 파일 수정

**예외** — 아래는 위임 없이 직접 처리한다.
- 읽기 전용 조사 (`Read`, `Grep`, `Glob`, `git log/diff`, 빌드·테스트 실행)
- `.claude/` 아래 설정 파일 및 이 `CLAUDE.md` 수정
- 사용자가 "직접 해줘"라고 명시한 경우

## 위임 방법

`Agent` 툴을 `subagent_type: "coder"`로 호출한다. 프롬프트에는 다음을 포함한다.

1. 목표 한 줄
2. 수정/생성할 파일 경로 목록
3. 단계별 구현 지시 (이미 분석해 둔 내용 — 기존 클래스명, 시그니처, 패턴 —을 함께 넘겨 재탐색을 줄인다)
4. 검증 방법 (`./mvnw -q compile`, `./mvnw -q test`)
5. 손대면 안 되는 범위

`coder`가 보고를 돌려주면 diff를 읽고 리뷰한 뒤, 수정이 필요하면 `SendMessage`로 같은 에이전트에 이어서 지시한다 (새로 `Agent`를 띄우면 컨텍스트가 초기화된다).

## 코드 컨벤션

- 생성자 주입 사용, 필드 `@Autowired` 금지
- `pom.xml` 의존성은 Spring Boot 부모 BOM이 관리하면 `<version>` 생략
- 비밀값은 `application.properties`에 `${ENV_VAR}`로 참조, 하드코딩 금지

## 명령어

```
./mvnw -q compile     # 컴파일
./mvnw -q test        # 테스트
./mvnw -q package     # war 빌드
```
