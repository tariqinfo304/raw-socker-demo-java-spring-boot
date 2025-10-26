package com.example.socketdemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(simpleTextSocketHandler(), "/chat")
                .setAllowedOrigins("*");
    }

    @Bean
    public SimpleTextSocketHandler simpleTextSocketHandler() {
        return new SimpleTextSocketHandler();
    }
}
