package com.example.shopmanagementservice.service;

import com.example.shopmanagementservice.dto.ServiceInteractionEvent;
import com.example.shopmanagementservice.dto.ServiceInteractionRequest;
import com.example.shopmanagementservice.dto.ServiceInteractionResponse;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class InteractionLogService {

    private static final int MAX_EVENTS = 300;
    private final ConcurrentLinkedDeque<ServiceInteractionEvent> events = new ConcurrentLinkedDeque<>();

    public ServiceInteractionResponse record(ServiceInteractionRequest request) {
        Instant receivedAt = Instant.now();
        ServiceInteractionEvent event = ServiceInteractionEvent.builder()
                .sourceService(request.getSourceService())
                .sourceApi(request.getSourceApi())
                .sourceMethod(request.getSourceMethod())
                .requestId(request.getRequestId())
                .details(request.getDetails())
                .sourceTimestamp(request.getTimestamp())
                .receivedAt(receivedAt)
                .build();

        events.addFirst(event);
        while (events.size() > MAX_EVENTS) {
            events.removeLast();
        }

        log.info("Received cross-service interaction sourceService={} sourceApi={} requestId={}",
                event.getSourceService(), event.getSourceApi(), event.getRequestId());

        return ServiceInteractionResponse.builder()
                .status("ACCEPTED")
                .targetService("SHOP-MS")
                .requestId(event.getRequestId())
                .receivedAt(receivedAt)
                .build();
    }

    public List<ServiceInteractionEvent> getEvents() {
        return List.copyOf(events);
    }
}
