package com.tekup.weekflow.controller;

import com.tekup.weekflow.dto.ChatMessageRequest;
import com.tekup.weekflow.model.ChatMessage;
import com.tekup.weekflow.service.ChatService;
import com.tekup.weekflow.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping("/{teamId}")
    public ResponseEntity<List<ChatMessage>> history(@PathVariable String teamId) {
        return ResponseEntity.ok(chatService.history(teamId, SecurityUtils.currentUser()));
    }

    @PostMapping
    public ResponseEntity<ChatMessage> send(@Valid @RequestBody ChatMessageRequest request) {
        return ResponseEntity.ok(chatService.send(request, SecurityUtils.currentUser()));
    }
}
