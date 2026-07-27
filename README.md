# springai2

Spring AI 활용 실습 프로젝트. Spring Boot 4.0.7 / Java 17 / Spring AI 2.0.0 / JSP·JSTL / war 패키징.

프롬프트 템플릿과 구조화 출력(Step 1~4)에서 시작해, 같은 대화 기능을 저장소만 바꿔가며 네 번 구현하는 ChatMemory(Step 5~8)까지 다룬다.

## 빠른 시작 (IntelliJ)

1. `.env` 준비
   ```bash
   cp .env.example .env   # GROQ_API_KEY, GEMINI_API_KEY 입력
   ```
2. `Springai2Application` 의 `main()` 을 IntelliJ에서 실행 (최초 1회, Run Configuration 자동 생성)
3. **`Run/Debug Configurations` → `Modify options` → `Add dependencies with "provided" scope to classpath` 체크**
   (Tomcat, Jasper가 `provided` 스코프라 이 옵션 없이는 기동에 실패한다)
4. `http://localhost:8080/` 접속

> `Settings → Build, Execution, Deployment → Compiler → Annotation Processors` 에서
> `Enable annotation processing` 이 켜져 있어야 한다 (Lombok 사용).

## Step 목록

| Step | URL | 배우는 내용 |
|---|---|---|
| 1 | `/step1` | `PromptTemplate` / `ChatClient.param()` / `SystemPromptTemplate` — 프롬프트 템플릿화 세 가지 방법 |
| 2 | `/step2` | `.entity()` 로 응답을 record / `List<String>` / `Map` 으로 바로 받기 |
| 3 | `/step3` | `BeanOutputConverter` 를 직접 써서 포맷 지침·원본 응답·변환 결과를 눈으로 확인 |
| 4 | `/step4` | `Advisor` 체인 — `SimpleLoggerAdvisor` + 직접 만든 `TimingLoggerAdvisor` |
| 5 | `/step5` | `MessageWindowChatMemory` + `InMemoryChatMemoryRepository`, `conversationId` |
| 6 | `/step6` | Spring AI 내장 `JdbcChatMemoryRepository` 로 영속화 (`SPRING_AI_CHAT_MEMORY`) |
| 7 | `/step7` | `ChatMemoryRepository` 를 MyBatis로 직접 구현 (`chat_message_mybatis`) |
| 8 | `/step8` | 같은 계약을 JPA로 구현 (`chat_message_jpa`) |

Step 5~8은 화면도 서비스 코드도 사실상 같다. **바뀌는 것은 `ChatMemory` 에 물린 저장소 구현체뿐**이라는 점이 이 구간의 핵심이다.

## H2 콘솔

Step 6~8에서 실제로 무엇이 저장되는지 직접 확인할 수 있다.

- 주소: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/chatdb`
- User: `sa` / 비밀번호 없음

```sql
SELECT * FROM SPRING_AI_CHAT_MEMORY  ORDER BY conversation_id, sequence_id;  -- Step 6
SELECT * FROM chat_message_mybatis   ORDER BY conversation_id, seq;          -- Step 7
SELECT * FROM chat_message_jpa       ORDER BY conversation_id, seq;          -- Step 8
```

DB 파일은 프로젝트 루트의 `data/` 아래 생성되며 `.gitignore` 에 등록되어 있다.

## 명령어

```bash
./mvnw -q compile     # 컴파일
./mvnw -q test        # 테스트 (컨텍스트 로딩 검증)
./mvnw -q package     # war 빌드
```

상세한 실습 순서와 확인 질문은 [`EXERCISE.md`](./EXERCISE.md) 를 참고한다.

---

`.env` 에는 실제 API 키가 들어가므로 절대 커밋하지 않는다.
