package com.example.it213_ss5_bai5.controller;

import com.example.it213_ss5_bai5.dto.ChatRequest;
import com.example.it213_ss5_bai5.dto.ChatResponse;
import com.example.it213_ss5_bai5.service.CrmSupportAgentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final CrmSupportAgentService agent;

    public ChatController(CrmSupportAgentService agent) { this.agent = agent; }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(agent.chat(request));
    }
}
