package com.example.productstockservice.controller;

import com.example.productstockservice.dto.ServiceInteractionEvent;
import com.example.productstockservice.dto.ServiceInteractionRequest;
import com.example.productstockservice.dto.ServiceInteractionResponse;
import com.example.productstockservice.service.InteractionLogService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/integration")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionLogService interactionLogService;

    @PostMapping("/interactions")
    public ResponseEntity<ServiceInteractionResponse> receiveInteraction(
            @RequestBody ServiceInteractionRequest request) {
        return ResponseEntity.ok(interactionLogService.record(request));
    }

    @GetMapping("/interactions")
    public ResponseEntity<List<ServiceInteractionEvent>> getInteractions() {
        return ResponseEntity.ok(interactionLogService.getEvents());
    }
}
