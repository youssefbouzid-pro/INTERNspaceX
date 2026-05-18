package com.tekup.weekflow.service;

import com.tekup.weekflow.model.ChatMessage;
import com.tekup.weekflow.model.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RealtimeService {

    private final SimpMessagingTemplate messagingTemplate;

    public void pushNotification(String userId, Notification notification) {
        messagingTemplate.convertAndSend("/topic/notifications/" + userId, notification);
    }

    public void pushChatMessage(String teamId, ChatMessage message) {
        messagingTemplate.convertAndSend("/topic/chat/" + teamId, message);
    }
}
