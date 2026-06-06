package com.livraisonexpress.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.Instant;
import java.util.Map;

@Controller
public class LivraisonWsController {

    private static final Logger log = LoggerFactory.getLogger(LivraisonWsController.class);
    private final SimpMessagingTemplate messagingTemplate;

    public LivraisonWsController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/livraison.updateStatus")
    public void updateStatus(@Payload Map<String, Object> payload) {
        try {
            payload.put("timestamp", Instant.now().toString());
            messagingTemplate.convertAndSend("/topic/livraisons", payload);
        } catch (Exception e) {
            log.warn("Erreur WS updateStatus: {}", e.getMessage());
        }
    }

    @MessageMapping("/alerte.sendUrgence")
    public void sendUrgence(@Payload Map<String, Object> payload) {
        try {
            payload.put("timestamp", Instant.now().toString());
            messagingTemplate.convertAndSend("/topic/alertes", payload);
        } catch (Exception e) {
            log.warn("Erreur WS sendUrgence: {}", e.getMessage());
        }
    }
}
