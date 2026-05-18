package com.tekup.weekflow.repository;

import com.tekup.weekflow.model.ChatMessage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {
    List<ChatMessage> findByTeamIdOrderByTimestampAsc(String teamId);
}
