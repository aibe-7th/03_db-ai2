-- Step 7 (MyBatis) 용 테이블. Step 8의 chat_message_jpa 는 JPA ddl-auto 가 만들고,
-- Step 6의 SPRING_AI_CHAT_MEMORY 는 Spring AI 의 스키마 초기화가 만든다.
CREATE TABLE IF NOT EXISTS chat_message_mybatis (
    conversation_id VARCHAR(64) NOT NULL,
    message_type    VARCHAR(20) NOT NULL,
    content         CLOB        NOT NULL,
    seq             INT         NOT NULL
);

CREATE INDEX IF NOT EXISTS chat_message_mybatis_conversation_id_seq_idx
    ON chat_message_mybatis (conversation_id, seq);
