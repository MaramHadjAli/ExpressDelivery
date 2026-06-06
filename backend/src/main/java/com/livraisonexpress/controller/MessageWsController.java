package com.livraisonexpress.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Controller
public class MessageWsController {

    private static final Logger log = LoggerFactory.getLogger(MessageWsController.class);
    private final SimpMessagingTemplate messagingTemplate;

    public MessageWsController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload Map<String, Object> message) {
        try {
            message.put("timestamp", System.currentTimeMillis());
            messagingTemplate.convertAndSend("/topic/messages", message);
        } catch (Exception e) {
            log.error("Erreur d'envoi", e);
        }
    }

    @MessageMapping("/chat.addUser")
    public void addUser(@Payload Map<String, Object> message) {
        try {
            Map<String, Object> systemMessage = new HashMap<>(message);
            systemMessage.put("content", "User joined");
            systemMessage.put("timestamp", System.currentTimeMillis());
            messagingTemplate.convertAndSend("/topic/messages", systemMessage);
        } catch (Exception e) {
            log.error("Erreur d'ajout utilisateur", e);
        }
    }
}
