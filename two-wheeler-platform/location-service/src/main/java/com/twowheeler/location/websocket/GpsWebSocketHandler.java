package com.twowheeler.location.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.twowheeler.location.dto.GpsPositionDto;
import com.twowheeler.location.service.LivePositionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Primary GPS streaming channel — tow driver app connects here via WebSocket.
 *
 * Connection URL: ws://location-service/ws/tracking/{driverId}/{towRequestId}
 *
 * Flow:
 *   1. Driver app opens WebSocket connection when job is accepted
 *   2. Driver app sends a GpsPositionDto JSON message every ~3-5 seconds
 *   3. This handler updates Redis (live position + trip waypoint list)
 *   4. Customer app and dispatch can read the live position via REST
 *      (GET /api/v1/tracking/driver/{driverId}/position) which reads from Redis
 *
 * This is genuinely reactive end-to-end — no blocking calls, which is exactly
 * why this one service uses WebFlux while everything else uses Spring MVC
 * (Phase 1 decision: WebFlux only where long-lived connections justify it).
 *
 * Reconnection handling: if the WebSocket drops (tunnel, poor signal),
 * the REST fallback endpoint (POST /tracking/driver/{id}/position) keeps
 * positions flowing until the driver app reconnects the socket.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GpsWebSocketHandler implements WebSocketHandler {

    private final LivePositionService livePositionService;
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        // Path: /ws/tracking/{driverId}/{towRequestId}
        String path = session.getHandshakeInfo().getUri().getPath();
        String[] segments = path.split("/");

        if (segments.length < 5) {
            log.warn("Invalid WebSocket path: {}", path);
            return session.close();
        }

        java.util.UUID driverId     = java.util.UUID.fromString(segments[3]);
        java.util.UUID towRequestId = java.util.UUID.fromString(segments[4]);

        log.info("WebSocket connection opened: driverId={} towRequestId={}", driverId, towRequestId);

        Flux<WebSocketMessage> incoming = session.receive()
            .doOnNext(message -> log.debug("Received GPS ping from driverId={}", driverId))
            .flatMap(message -> {
                try {
                    String payload = message.getPayloadAsText();
                    GpsPositionDto position = objectMapper.readValue(payload, GpsPositionDto.class);

                    return livePositionService.updatePosition(driverId, towRequestId, position)
                        .thenReturn(message);

                } catch (Exception e) {
                    log.error("Failed to parse GPS message from driverId={}", driverId, e);
                    return Mono.empty();
                }
            })
            .doOnError(e -> log.error("WebSocket error for driverId={}", driverId, e))
            .doFinally(signal -> log.info("WebSocket connection closed: driverId={} signal={}",
                driverId, signal));

        // Acknowledge each message back to driver (keeps connection alive, confirms receipt)
        return session.send(
            incoming.map(msg -> session.textMessage("{\"status\":\"ack\"}"))
        );
    }
}
