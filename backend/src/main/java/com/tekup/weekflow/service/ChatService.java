package com.tekup.weekflow.service;

import com.tekup.weekflow.dto.ChatMessageRequest;
import com.tekup.weekflow.model.ChatMessage;
import com.tekup.weekflow.model.NotificationType;
import com.tekup.weekflow.model.Team;
import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final TeamAccessService teamAccessService;
    private final RealtimeService realtimeService;
    private final InternNotificationService internNotificationService;

    public List<ChatMessage> history(String teamId, User user) {
        teamAccessService.assertTeamAccess(user, teamId);
        return chatMessageRepository.findByTeamIdOrderByTimestampAsc(teamId);
    }

    public ChatMessage send(ChatMessageRequest request, User user) {
        teamAccessService.assertTeamAccess(user, request.getTeamId());
        ChatMessage message = chatMessageRepository.save(ChatMessage.builder()
                .senderId(user.getId())
                .teamId(request.getTeamId())
                .content(request.getContent())
                .fileName(request.getFileName())
                .build());
        realtimeService.pushChatMessage(request.getTeamId(), message);
        Team team = teamAccessService.requireTeam(request.getTeamId());
        for (String memberId : team.getMemberIds()) {
            if (!memberId.equals(user.getId())) {
                internNotificationService.notify(memberId, NotificationType.MESSAGE_RECEIVED,
                        "New team message", user.getFullName() + ": " + request.getContent());
            }
        }
        return message;
    }
}
