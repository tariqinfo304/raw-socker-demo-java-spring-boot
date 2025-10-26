package com.example.socketdemo.config;

import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

public class SimpleTextSocketHandler extends TextWebSocketHandler {

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("🔗 WebSocket connected: " + session.getId());
    }
    

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message)
            throws Exception {
        String received = message.getPayload();
        System.out.println("📨 Received: " + received);


        // Send response back to the same client
        session.sendMessage(new TextMessage("Server echo: " + received));
    }
}
