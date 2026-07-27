package com.example.springai2.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    List<ChatMessageRow> findByConversationId(String conversationId);

    List<String> findConversationIds();

    void insertAll(@Param("rows") List<ChatMessageRow> rows);

    void deleteByConversationId(String conversationId);

}
