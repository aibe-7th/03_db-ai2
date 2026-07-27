# Spring AI 활용 실습 가이드

이 문서는 강의 자료(Spring AI 활용)를 따라가며 Step 1 ~ Step 8 을 순서대로 실습하기 위한 상세 가이드다.

전반부(Step 1~4)는 **프롬프트를 어떻게 만들고, 응답을 어떻게 받아내고, 호출을 어떻게 감쌀 것인가**를 다룬다.
후반부(Step 5~8)는 **같은 대화 기능을 저장소만 바꿔가며 네 번 구현**하면서 `ChatMemoryRepository` 라는 계약을 익힌다.

## 0. 사전 준비

- JDK 17
- IntelliJ IDEA
- API 키 발급 (무료 티어 제공)
  - Groq: `https://console.groq.com`
  - Google AI Studio(Gemini): `https://aistudio.google.com/apikey`

```bash
cp .env.example .env   # 이후 GROQ_API_KEY, GEMINI_API_KEY 값을 실제 키로 채운다
```

> 이 프로젝트의 실습 화면은 **모두 Groq 키만 있으면 동작한다.** Gemini는 `geminiChatClient` 빈으로 등록만 되어 있다.

### IntelliJ 실행 방법

1. `Springai2Application` 의 `main()` 옆 초록 삼각형으로 **최초 1회 실행** (Run Configuration 자동 생성)
2. **`Run/Debug Configurations` → `Modify options` → `Add dependencies with "provided" scope to classpath` 체크.**
   `spring-boot-starter-tomcat` 과 `tomcat-embed-jasper` 가 모두 `provided` 스코프라, 이 옵션 없이는 기동에 실패한다.
3. `Working directory` 는 프로젝트 루트여야 `file:.env` 와 `jdbc:h2:file:./data/chatdb` 경로가 정상 해석된다.
4. `Settings → Compiler → Annotation Processors` 에서 `Enable annotation processing` 확인 (Lombok)
5. `http://localhost:8080/` 접속

### 메시지의 네 가지 역할

Step 1부터 계속 등장하므로 먼저 정리한다. Spring AI의 `MessageType` 은 다음 네 가지다.

| 역할 | 클래스 | 용도 |
|---|---|---|
| `SYSTEM` | `SystemMessage` | 모델의 정체성·말투·규칙을 지정. 대화 맨 앞에 한 번 |
| `USER` | `UserMessage` | 사용자의 입력 |
| `ASSISTANT` | `AssistantMessage` | 모델의 응답. 대화 이력에 다시 넣어야 맥락이 이어진다 |
| `TOOL` | `ToolResponseMessage` | 도구(함수) 호출 결과. 이 프로젝트의 범위 밖이다 |

---

## Step 1 — `PromptTemplate` (`/step1`)

### 무엇을 배우나

프롬프트를 문자열 이어붙이기(`"..." + topic + "..."`)로 만들면 재사용도 검증도 어렵다.
`{변수}` 자리를 둔 **템플릿**으로 관리하는 세 가지 방법을 비교한다.

### 관련 파일
- `src/main/java/com/example/springai2/service/PromptTemplateService.java`
- `src/main/java/com/example/springai2/controller/Step1PromptTemplateController.java`
- `src/main/webapp/WEB-INF/views/step1.jsp`

### 핵심 코드

**① `PromptTemplate` + `ChatModel`** — 템플릿에 Map으로 값을 채워 `Prompt` 객체를 만들고 저수준 API에 넘긴다.

```java
PromptTemplate promptTemplate = new PromptTemplate("{topic}에 대한 {adjective} 농담을 하나 해줘.");
Prompt prompt = promptTemplate.create(Map.of("topic", topic, "adjective", adjective));
return chatModel.call(prompt).getResult().getOutput().getText();
```

**② `ChatClient` 의 `user(...).param(...)`** — `Prompt` 객체를 만들지 않고 체인 안에서 끝낸다.

```java
return chatClient.prompt()
        .user(u -> u.text("{composer}의 대표 영화음악 5편을 목록으로 알려줘.")
                .param("composer", composer))
        .call()
        .content();
```

**③ `SystemPromptTemplate`** — 시스템 메시지도 템플릿으로 만들고, 사용자 메시지와 리스트로 묶는다.

```java
SystemPromptTemplate systemPromptTemplate =
        new SystemPromptTemplate("너는 {persona}다. 그 말투와 관점을 끝까지 유지해서 답해라.");
Message systemMessage = systemPromptTemplate.createMessage(Map.of("persona", persona));
Message userMessage = new UserMessage(question);

Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
return chatModel.call(prompt).getResult().getOutput().getText();
```

### 실행해 보기
1. `http://localhost:8080/step1` 접속
2. ① 폼에 주제 `고양이`, 형용사 `썰렁한` 을 넣고 실행
3. ② 폼에 작곡가 `한스 짐머` 를 넣고 실행
4. ③ 폼에 페르소나 `조선시대 훈장`, 질문 `자바가 뭔가요?` 를 넣고 실행. 말투가 페르소나대로 바뀌는지 확인
5. ③에서 페르소나만 `해적선 선장` 으로 바꿔 같은 질문을 다시 던져 본다

### 확인 질문
- ①과 ②는 결과적으로 같은 일을 한다. `ChatModel` 대신 `ChatClient` 를 쓰면 무엇이 편해지는가?
- ③에서 시스템 메시지를 넣는 것과, 같은 내용을 사용자 메시지 앞에 그냥 이어붙이는 것은 무엇이 다른가?
- `PromptTemplateService` 는 `ChatModel` 에 `@Qualifier("openAiChatModel")` 을 붙였다. 이걸 빼면 왜 기동이 실패하는가?

---

## Step 2 — 구조화 출력 `.entity()` (`/step2`)

### 무엇을 배우나

모델은 문자열을 돌려준다. 그걸 손으로 파싱하는 대신 **자바 타입으로 바로 받는다.**
`.entity()` 는 내부적으로 `StructuredOutputConverter` 를 써서 두 단계를 대신 처리한다.

1. 대상 타입의 스키마로부터 **포맷 지침**을 만들어 프롬프트 끝에 덧붙인다
2. 돌아온 문자열을 **파싱해 객체로 변환**한다

### 관련 파일
- `src/main/java/com/example/springai2/dto/MovieRecommendation.java`
- `src/main/java/com/example/springai2/service/StructuredOutputService.java`
- `src/main/java/com/example/springai2/controller/Step2StructuredController.java`
- `src/main/webapp/WEB-INF/views/step2.jsp`

### 핵심 코드

```java
public record MovieRecommendation(String title, int year, String genre, String reason) {}
```

```java
// ① record 로 (BeanOutputConverter 가 쓰인다)
.call().entity(MovieRecommendation.class);

// ② List<String> 으로 (ListOutputConverter)
.call().entity(new ListOutputConverter(new DefaultConversionService()));

// ③ Map<String, Object> 로 (스키마를 미리 정하지 않는다)
.call().entity(new ParameterizedTypeReference<Map<String, Object>>() {});
```

### 실행해 보기
1. `http://localhost:8080/step2` 접속
2. ① 폼에 키워드 `우주` 를 넣고 실행 → 제목/연도/장르/추천이유가 표로 나온다
3. ② 폼에 같은 키워드를 넣고 실행 → 번호 매겨진 제목 목록이 나온다
4. ③ 폼에 같은 키워드를 넣고 실행 → key/value 표가 나온다. **키 이름이 실행할 때마다 조금씩 달라질 수 있다**는 점을 확인한다

### 확인 질문
- 코드 어디에도 "JSON으로 답해줘" 라고 쓰지 않았는데 어떻게 `MovieRecommendation` 으로 매핑되는가?
- ③(`Map`)은 ①(`record`)에 비해 무엇이 편하고 무엇이 위험한가?
- 모델이 스키마를 무시한 엉뚱한 형식으로 답하면 어떻게 될까? (Step 3에서 원본 텍스트를 직접 본다)

---

## Step 3 — `BeanOutputConverter` 수동 2단계 (`/step3`)

### 무엇을 배우나

Step 2의 `.entity()` 가 **감춰 준 두 단계를 직접 손으로** 수행해, 그 안에서 무슨 일이 벌어지는지 눈으로 확인한다.

### 관련 파일
- `src/main/java/com/example/springai2/service/ConverterService.java`
- `src/main/java/com/example/springai2/dto/ConversionResult.java`
- `src/main/java/com/example/springai2/controller/Step3ConverterController.java`
- `src/main/webapp/WEB-INF/views/step3.jsp`

### 핵심 코드

```java
BeanOutputConverter<MovieRecommendation> converter =
        new BeanOutputConverter<>(MovieRecommendation.class);

// (1) 포맷 지침을 프롬프트에 직접 덧붙인다
String formatInstruction = converter.getFormat();
Prompt prompt = PromptTemplate.builder()
        .template("{keyword} 분위기의 영화를 추천해줘.\n{format}")
        .variables(Map.of("keyword", keyword, "format", formatInstruction))
        .build()
        .create();

// (2) 돌아온 원본 텍스트를 직접 변환한다
String rawText = chatModel.call(prompt).getResult().getOutput().getText();
MovieRecommendation movie = converter.convert(rawText);
```

### 실행해 보기
1. `http://localhost:8080/step3` 접속, 키워드 `복수` 입력
2. **① 포맷 지침**을 읽어 본다. `MovieRecommendation` 의 필드로부터 만들어진 JSON Schema가 그대로 들어 있다
3. **② 원본 텍스트**를 본다. 모델이 실제로 무엇을 뱉었는지 (때로 ```json 코드블록으로 감싸서 준다)
4. **③ 변환된 객체**가 ②로부터 만들어진 것임을 확인한다
5. Step 2의 ① 결과와 비교해 본다 — 최종 결과는 같고, 과정만 드러났을 뿐이다

### 확인 질문
- `converter.getFormat()` 이 만든 지침을 프롬프트에서 빼면 어떤 일이 벌어질까?
- 모델이 JSON 앞뒤에 설명 문장을 붙여 답했다면, `convert()` 는 어떻게 처리할까?
- Step 2와 Step 3 중 실무에서는 어느 쪽을 쓰겠는가? Step 3의 방식이 유용한 상황은 언제일까?

---

## Step 4 — `Advisor` 체인 (`/step4`)

### 무엇을 배우나

`Advisor` 는 `ChatClient` 호출을 **감싸는 인터셉터**다. 요청이 모델로 나가기 전과 응답이 돌아온 후에 끼어들 수 있고,
여러 개를 얹으면 **체인**을 이룬다. Step 5~8의 `MessageChatMemoryAdvisor` 도 같은 구조 위에 서 있다.

### 관련 파일
- `src/main/java/com/example/springai2/advisor/TimingLoggerAdvisor.java`
- `src/main/java/com/example/springai2/service/AdvisorChatService.java`
- `src/main/java/com/example/springai2/controller/Step4AdvisorController.java`
- `src/main/webapp/WEB-INF/views/step4.jsp`

### 핵심 코드

`CallAdvisor` 인터페이스가 요구하는 것은 세 가지다: `adviseCall()`, `getName()`, `getOrder()`.

```java
public class TimingLoggerAdvisor implements CallAdvisor {

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        long start = System.currentTimeMillis();
        log.info("[TimingLoggerAdvisor] 호출 시작 - prompt: {}", request.prompt().getContents());

        ChatClientResponse response = chain.nextCall(request);   // ← 체인의 다음으로 넘긴다

        log.info("[TimingLoggerAdvisor] 호출 종료 - 소요 시간 {} ms", System.currentTimeMillis() - start);
        return response;
    }

    @Override public String getName()  { return "TimingLoggerAdvisor"; }
    @Override public int    getOrder() { return 0; }   // 값이 작을수록 체인 바깥쪽
}
```

호출별로 얹는다.

```java
return chatClient.prompt()
        .advisors(new SimpleLoggerAdvisor(), new TimingLoggerAdvisor())
        .user(question)
        .call()
        .content();
```

`SimpleLoggerAdvisor` 의 로그를 보려면 `application.properties` 에 아래가 필요하다.

```properties
logging.level.org.springframework.ai.chat.client.advisor=DEBUG
```

### 실행해 보기
1. `http://localhost:8080/step4` 접속, 아무 질문이나 입력
2. **화면이 아니라 IntelliJ 콘솔 로그를 본다.** 답변 자체는 Advisor가 없을 때와 같다
3. `SimpleLoggerAdvisor` 가 남긴 요청/응답 전문과 `TimingLoggerAdvisor` 가 찍은 소요 시간(ms)을 확인한다
4. `chain.nextCall(request)` 앞뒤로 로그가 나뉘어 찍히는 순서를 확인한다

### 확인 질문
- `chain.nextCall(request)` 를 호출하지 않고 그냥 값을 만들어 반환하면 어떻게 될까? (캐시나 차단 필터를 이렇게 만든다)
- `getOrder()` 값이 작을수록 체인의 바깥쪽에 놓인다. 전체 소요 시간을 재려면 왜 바깥쪽이어야 하나?
- 이 Advisor를 `ChatClient.builder().defaultAdvisors(...)` 로 고정하는 것과, 호출마다 `.advisors(...)` 로 얹는 것은 어떻게 다른가?

---

# Step 5 ~ 8 — 같은 기능, 저장소만 교체

여기부터가 이 강의의 축이다. **Step 5, 6, 7, 8은 화면도 서비스 코드도 사실상 동일하다.**
바뀌는 것은 `ChatMemory` 에 물린 `ChatMemoryRepository` 구현체 하나뿐이다.

### 왜 대화 기억이 필요한가

LLM API는 **상태가 없다(stateless).** 이전에 무슨 말을 주고받았는지 모델은 기억하지 못한다.
"대화가 이어지는" 것처럼 보이는 것은, 매 호출마다 클라이언트가 **이전 대화를 프롬프트 앞에 다시 붙여 보내기** 때문이다.
Spring AI에서 그 일을 하는 것이 `MessageChatMemoryAdvisor` 다.

### 구조

```
ChatClient
   └─ MessageChatMemoryAdvisor   ← 호출 전: 이전 대화를 프롬프트에 끼워 넣음 / 호출 후: 새 메시지를 저장
        └─ ChatMemory                      (MessageWindowChatMemory — 최근 N개만 유지)
             └─ ChatMemoryRepository       ← Step 5~8에서 바뀌는 것은 오직 이것
```

`ChatMemoryRepository` 가 요구하는 메서드는 **딱 4개**다.

| 메서드 | 의미 |
|---|---|
| `List<String> findConversationIds()` | 저장된 대화 ID 목록 |
| `List<Message> findByConversationId(String)` | 한 대화의 메시지 전체를 순서대로 |
| `void saveAll(String, List<Message>)` | **해당 대화의 메시지를 전부 주어진 목록으로 교체** |
| `void deleteByConversationId(String)` | 한 대화를 삭제 |

`saveAll` 이 "추가"가 아니라 **"전체 교체"** 라는 점이 중요하다. 그래서 Step 7·8의 구현도 DELETE 후 INSERT다.
(내장 `JdbcChatMemoryRepository` 도 같은 방식으로 구현되어 있다.)

### `conversationId`

어느 대화에 속하는 메시지인지 구분하는 키다. 호출할 때 Advisor 파라미터로 넘긴다.

```java
chatClient.prompt()
        .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
        .user(message)
        .call()
        .content();
```

### `MessageWindowChatMemory`

대화가 길어지면 토큰이 폭증한다. **최근 N개 메시지만 남기고 오래된 것은 버리는** 전략이다.
이 프로젝트는 `maxMessages(10)` 으로 설정했다 (`ChatMemoryConfig`).

### 빈 구성 (`config/ChatMemoryConfig.java`)

저장소가 4개이므로 `ChatMemory` 빈도 `ChatClient` 빈도 4개다. 주입은 전부 `@Qualifier` 로 이름을 지정한다.

```java
private ChatMemory messageWindow(ChatMemoryRepository repository) {
    return MessageWindowChatMemory.builder()
            .chatMemoryRepository(repository)
            .maxMessages(10)
            .build();
}

private ChatClient chatClientWith(ChatModel chatModel, ChatMemory chatMemory) {
    return ChatClient.builder(chatModel)
            .defaultSystem(SYSTEM_PROMPT)
            .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
            .build();
}
```

| ChatMemory 빈 | 저장소 | ChatClient 빈 | 서비스 |
|---|---|---|---|
| `inMemoryChatMemory` | `InMemoryChatMemoryRepository` | `step5ChatClient` | `MemoryChatService` |
| `jdbcChatMemory` | `JdbcChatMemoryRepository` (내장) | `step6ChatClient` | `JdbcMemoryChatService` |
| `myBatisChatMemory` | `MyBatisChatMemoryRepository` (직접 구현) | `step7ChatClient` | `MyBatisMemoryChatService` |
| `jpaChatMemory` | `JpaChatMemoryRepository` (직접 구현) | `step8ChatClient` | `JpaMemoryChatService` |

---

## Step 5 — 인메모리 `ChatMemory` (`/step5`)

### 무엇을 배우나

가장 단순한 저장소로 대화 기억의 동작 자체를 확인한다. `conversationId` 로 맥락이 분리되는 것,
그리고 **메모리에만 있으므로 재시작하면 사라진다**는 한계까지가 이 Step의 내용이다.

### 관련 파일
- `src/main/java/com/example/springai2/config/ChatMemoryConfig.java`
- `src/main/java/com/example/springai2/service/MemoryChatService.java`
- `src/main/java/com/example/springai2/controller/Step5MemoryController.java`
- `src/main/webapp/WEB-INF/views/step5.jsp`

### 핵심 코드

```java
@Service
@RequiredArgsConstructor
public class MemoryChatService {

    @Qualifier("step5ChatClient")
    private final ChatClient chatClient;

    @Qualifier("inMemoryChatMemory")
    private final ChatMemory chatMemory;

    public String ask(String conversationId, String message) {
        return chatClient.prompt()
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .user(message)
                .call()
                .content();
    }

    public List<MessageView> history(String conversationId) {
        return MessageView.from(chatMemory.get(conversationId));
    }
}
```

### 실행해 보기
1. `http://localhost:8080/step5` 접속 (`conversationId` 기본값 `demo`)
2. `내 이름은 홍길동이야` 를 보낸다
3. 이어서 `내 이름이 뭐라고 했지?` 를 보낸다 → **기억하고 답한다**
4. 화면 아래 대화 이력 표에 USER / ASSISTANT 가 번갈아 쌓이는 것을 확인한다
5. `conversationId` 를 `other` 로 바꾸고 다시 `내 이름이 뭐라고 했지?` → **모른다고 답한다** (맥락 분리)
6. **앱을 재시작하고** `conversationId` 를 `demo` 로 두고 같은 질문 → **역시 모른다** (휘발)

### 확인 질문
- 3번에서 모델이 이름을 기억한 것은 모델이 상태를 가져서일까, 아니면 다른 이유일까?
- `conversationId` 를 지정하지 않으면 여러 사용자의 대화가 어떻게 섞일까?
- `maxMessages(10)` 을 2로 줄이면 3번 실습 결과가 어떻게 달라질까?

---

## Step 6 — 내장 JDBC 저장소로 영속화 (`/step6`)

### 무엇을 배우나

Step 5의 휘발 문제를 해결한다. **서비스 코드는 그대로 두고 저장소만 바꾼다.**
Spring AI가 제공하는 `JdbcChatMemoryRepository` 를 쓰면 `SPRING_AI_CHAT_MEMORY` 테이블에 대화가 쌓인다.

### 관련 파일
- `src/main/java/com/example/springai2/config/ChatMemoryConfig.java`
- `src/main/java/com/example/springai2/service/JdbcMemoryChatService.java`
- `src/main/java/com/example/springai2/controller/Step6JdbcMemoryController.java`
- `src/main/webapp/WEB-INF/views/step6.jsp`

### 핵심 코드

`JdbcMemoryChatService` 는 Step 5의 `MemoryChatService` 와 **주입받는 빈 이름만 다르다.** 나머지는 한 글자도 다르지 않다.

```java
@Qualifier("step6ChatClient")
private final ChatClient chatClient;

@Qualifier("jdbcChatMemory")
private final ChatMemory chatMemory;
```

저장소 빈은 `ChatMemoryConfig` 에서 명시적으로 만든다.

```java
@Bean
public JdbcChatMemoryRepository jdbcChatMemoryRepository(JdbcTemplate jdbcTemplate, DataSource dataSource) {
    return JdbcChatMemoryRepository.builder()
            .jdbcTemplate(jdbcTemplate)
            .dialect(JdbcChatMemoryRepositoryDialect.from(dataSource))
            .build();
}
```

> 이 프로젝트는 `ChatMemoryRepository` 빈이 4개나 되므로 auto-configuration에 기대지 않고 직접 만든다.
> 다만 테이블 생성(스키마 초기화)은 auto-configuration에 맡긴다.
> ```properties
> spring.ai.chat.memory.repository.jdbc.initialize-schema=always
> ```

### 실행해 보기
1. `http://localhost:8080/step6` 접속, `conversationId` 는 `demo`
2. `내 이름은 홍길동이야` → `내 이름이 뭐라고 했지?` 로 기억을 확인
3. **애플리케이션을 완전히 종료했다가 다시 실행한다**
4. 다시 `/step6` 의 `demo` 대화로 접속 → **이력 표에 이전 대화가 그대로 남아 있고, 맥락도 이어진다**
5. `http://localhost:8080/h2-console` 접속
   - JDBC URL `jdbc:h2:file:./data/chatdb`, User `sa`, 비밀번호 없음
   ```sql
   SELECT * FROM SPRING_AI_CHAT_MEMORY ORDER BY conversation_id, sequence_id;
   ```
6. `conversation_id`, `content`, `type`, `timestamp`, `sequence_id` 컬럼에 무엇이 들어갔는지 확인한다

### 확인 질문
- Step 5와 Step 6의 서비스 코드를 나란히 놓고 비교해 보라. 실제로 다른 줄은 몇 줄인가?
- `type` 컬럼의 값은 무엇들인가? SYSTEM 메시지도 저장되어 있는가?
- 같은 질문을 계속 던져 메시지가 10개를 넘기면 테이블 행 수는 어떻게 되는가? (`maxMessages` 와 `saveAll` 의 관계)

---

## Step 7 — MyBatis로 `ChatMemoryRepository` 직접 구현 (`/step7`)

### 무엇을 배우나

이번에는 **인터페이스를 우리가 구현한다.** 메서드 4개만 채우면 Spring AI의 나머지 부품이 그대로 동작한다는 것을 확인한다.
테이블도 우리 스키마(`chat_message_mybatis`)를 쓴다.

### 관련 파일
- `src/main/resources/schema.sql`
- `src/main/java/com/example/springai2/mapper/ChatMessageRow.java`
- `src/main/java/com/example/springai2/mapper/ChatMessageMapper.java`
- `src/main/resources/mapper/ChatMessageMapper.xml`
- `src/main/java/com/example/springai2/repository/MyBatisChatMemoryRepository.java`
- `src/main/java/com/example/springai2/service/MyBatisMemoryChatService.java`
- `src/main/java/com/example/springai2/controller/Step7MyBatisMemoryController.java`
- `src/main/webapp/WEB-INF/views/step7.jsp`

### 핵심 코드

**테이블** (`schema.sql`, `spring.sql.init.mode=always` 로 실행된다)

```sql
CREATE TABLE IF NOT EXISTS chat_message_mybatis (
    conversation_id VARCHAR(64) NOT NULL,
    message_type    VARCHAR(20) NOT NULL,
    content         CLOB        NOT NULL,
    seq             INT         NOT NULL
);
```

**매퍼 XML** — 조회는 `ORDER BY seq`, 저장은 `<foreach>` 배치 INSERT다.

```xml
<insert id="insertAll">
    INSERT INTO chat_message_mybatis (conversation_id, message_type, content, seq)
    VALUES
    <foreach collection="rows" item="row" separator=",">
        (#{row.conversationId}, #{row.messageType}, #{row.content}, #{row.seq})
    </foreach>
</insert>
```

**저장소** — `saveAll` 의 계약이 "전체 교체"이므로 DELETE 후 INSERT다.

```java
@Override
@Transactional
public void saveAll(String conversationId, List<Message> messages) {
    chatMessageMapper.deleteByConversationId(conversationId);

    List<ChatMessageRow> rows = new ArrayList<>();
    for (Message message : messages) {
        if (message.getMessageType() == MessageType.TOOL) continue;   // TOOL 은 범위 밖
        rows.add(ChatMessageRow.builder()
                .conversationId(conversationId)
                .messageType(message.getMessageType().name())
                .content(message.getText())
                .seq(rows.size())          // 순서는 리스트 인덱스로
                .build());
    }
    if (!rows.isEmpty()) chatMessageMapper.insertAll(rows);
}
```

**되돌리기** — DB에는 문자열만 있으므로, 읽을 때 다시 `Message` 로 복원해야 한다.

```java
public Message toMessage() {
    return switch (MessageType.valueOf(this.messageType)) {
        case USER      -> new UserMessage(this.content);
        case ASSISTANT -> new AssistantMessage(this.content);
        case SYSTEM    -> new SystemMessage(this.content);
        default -> throw new IllegalStateException("지원하지 않는 메시지 타입: " + this.messageType);
    };
}
```

### 실행해 보기
1. `http://localhost:8080/step7` 접속, Step 5·6과 똑같이 이름을 알려주고 다시 물어본다
2. `/h2-console` 에서 확인
   ```sql
   SELECT * FROM chat_message_mybatis ORDER BY conversation_id, seq;
   ```
3. Step 6의 `SPRING_AI_CHAT_MEMORY` 와 컬럼 구성을 비교해 본다 (무엇이 있고 무엇이 없는가)
4. 메시지를 한 번 더 보낸 뒤 다시 조회해, **기존 행이 지워지고 전부 다시 들어갔는지** 확인한다

### 확인 질문
- `saveAll` 을 "지우고 다시 넣기" 대신 "새 메시지만 추가"로 구현하면 어떤 문제가 생기는가? (`MessageWindowChatMemory` 가 오래된 메시지를 버린다는 점을 떠올려 보라)
- `seq` 컬럼이 없다면 무엇이 깨지는가?
- `toMessage()` 에서 `messageType` 분기를 빠뜨리면 어떤 증상으로 나타날까?

---

## Step 8 — JPA로 같은 계약 구현 (`/step8`)

### 무엇을 배우나

Step 7과 **완전히 같은 계약**을 JPA로 구현한다. SQL은 사라지지만, `Message` ↔ 엔티티 변환 로직은 사라지지 않고
**엔티티 쪽으로 옮겨 갈 뿐**이라는 점을 확인한다.

### 관련 파일
- `src/main/java/com/example/springai2/entity/ChatMessageEntity.java`
- `src/main/java/com/example/springai2/repository/ChatMessageJpaRepository.java`
- `src/main/java/com/example/springai2/repository/JpaChatMemoryRepository.java`
- `src/main/java/com/example/springai2/service/JpaMemoryChatService.java`
- `src/main/java/com/example/springai2/controller/Step8JpaMemoryController.java`
- `src/main/webapp/WEB-INF/views/step8.jsp`

### 핵심 코드

**엔티티** — 테이블은 `ddl-auto=update` 가 만들어 준다. `schema.sql` 에 DDL을 쓸 필요가 없다.

```java
@Entity
@Table(name = "chat_message_jpa")
public class ChatMessageEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conversation_id", nullable = false, length = 64)
    private String conversationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false, length = 20)
    private MessageType messageType;

    @Lob @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "seq", nullable = false)
    private int seq;
}
```

**Spring Data 리포지터리** — 메서드 이름만으로 쿼리가 만들어진다.

```java
public interface ChatMessageJpaRepository extends JpaRepository<ChatMessageEntity, Long> {

    List<ChatMessageEntity> findByConversationIdOrderBySeqAsc(String conversationId);

    void deleteByConversationId(String conversationId);

    @Query("SELECT DISTINCT e.conversationId FROM ChatMessageEntity e")
    List<String> findDistinctConversationIds();
}
```

**저장소** — 계약은 Step 7과 동일하다.

```java
@Override
@Transactional
public void saveAll(String conversationId, List<Message> messages) {
    chatMessageJpaRepository.deleteByConversationId(conversationId);
    chatMessageJpaRepository.flush();       // DELETE 를 INSERT 보다 먼저 내보낸다
    chatMessageJpaRepository.saveAll(ChatMessageEntity.from(conversationId, messages));
}
```

### 실행해 보기
1. `http://localhost:8080/step8` 접속, Step 5~7과 똑같이 실습한다
2. `/h2-console` 에서 확인
   ```sql
   SELECT * FROM chat_message_jpa ORDER BY conversation_id, seq;
   ```
3. Step 7의 `chat_message_mybatis` 와 비교한다. `id` 컬럼이 늘어난 것 외에 실질적 차이가 있는가?
4. **Step 5 → 6 → 7 → 8 의 서비스 클래스 네 개를 나란히 열어 본다.** 실제로 다른 부분이 어디인지 확인한다

### 확인 질문
- `flush()` 를 빼면 어떤 문제가 생길 수 있는가? (JPA의 쓰기 지연을 떠올려 보라)
- MyBatis(Step 7)와 JPA(Step 8) 중 이 요구사항에는 어느 쪽이 더 잘 맞는다고 생각하는가? 근거는?
- 만약 Redis 저장소로 Step 9를 만든다면, 고쳐야 할 파일은 몇 개이고 어떤 것들인가?

---

## 부록 A — Lombok 주의사항

`@RequiredArgsConstructor` 가 만드는 생성자 파라미터에는 **필드의 `@Qualifier` 가 기본적으로 복사되지 않는다.**
이 프로젝트는 `ChatModel` 이 2개, `ChatClient` 가 6개(`chatClient`, `geminiChatClient`, `step5~8ChatClient`)이므로
`@Qualifier` 가 전달되지 않으면 `NoUniqueBeanDefinitionException` 으로 기동이 실패한다.

루트의 `lombok.config` 가 이 문제를 해결한다.

```
lombok.copyableAnnotations += org.springframework.beans.factory.annotation.Qualifier
```

## 부록 B — 자주 겪는 오류

| 증상 | 원인 | 해결 |
|---|---|---|
| 기동 시 Tomcat/JSP 관련 `ClassNotFoundException` | `provided` 스코프 의존성이 실행 classpath에 없음 | IntelliJ Run Configuration에서 `Add dependencies with "provided" scope to classpath` 체크 |
| 404 Not Found | JSP 경로 / ViewResolver 설정 | `spring.mvc.view.prefix=/WEB-INF/views/`, `suffix=.jsp` 와 실제 JSP 위치 확인 |
| 401 / 403 | `.env` 에 키 미입력 | 키가 없어도 기동은 되도록 되어 있다. 실제 호출 시점에만 인증 오류가 난다. `.env` 에 키를 채운다 |
| `NoUniqueBeanDefinitionException` | `@Qualifier` 누락 또는 `lombok.config` 미적용 | 필드에 `@Qualifier` 가 있는지, annotation processing이 켜져 있는지 확인 |
| `Table "CHAT_MESSAGE_MYBATIS" not found` | `schema.sql` 이 실행되지 않음 | `spring.sql.init.mode=always` 와 `spring.jpa.defer-datasource-initialization=true` 확인 |
| `Table "SPRING_AI_CHAT_MEMORY" not found` | Spring AI 스키마 초기화 미동작 | `spring.ai.chat.memory.repository.jdbc.initialize-schema=always` 확인 |
| MyBatis `BindingException: Invalid bound statement` | 매퍼 XML을 못 찾음 | `mybatis.mapper-locations=classpath:mapper/*.xml` 과 XML의 `namespace` 확인 |
| 대화를 기억하지 못함 | `conversationId` 가 매 요청 달라짐 | 폼의 `conversationId` 값이 유지되는지 확인 |

## 부록 C — 더 해보기

- `ChatMemoryConfig` 의 `maxMessages(10)` 을 2로 줄이고 Step 5~8을 다시 실습해, 어느 시점에 기억이 끊기는지 관찰하기
- Step 4의 `TimingLoggerAdvisor` 를 `step5ChatClient` 의 `defaultAdvisors` 에 추가해, `MessageChatMemoryAdvisor` 와의 실행 순서를 `getOrder()` 로 조정해 보기
- `ChatMemoryRepository` 를 구현한 세 번째 커스텀 저장소(예: 파일, Redis)를 만들어 Step 9를 추가해 보기
- `findConversationIds()` 를 화면에 노출해, 저장된 대화 목록을 골라 이어서 대화하는 기능 만들기
