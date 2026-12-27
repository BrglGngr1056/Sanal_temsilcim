package com.sanaltemsilcim.gorev2_resource.config;

import com.sanaltemsilcim.gorev4_academic.security.JwtService;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.config.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.socket.config.annotation.*;

import java.util.concurrent.ConcurrentHashMap;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private final JwtService jwt;
    private final ConcurrentHashMap<String, Authentication> sessions = new ConcurrentHashMap<>();

    public WebSocketConfig(JwtService jwt) {
        this.jwt = jwt;
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/queue");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-notifications");
        registry.addEndpoint("/ws-notifications-sockjs").withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(
                new ChannelInterceptor() {
                    @Override
                    public Message<?> preSend(Message<?> message, MessageChannel channel) {
                        StompHeaderAccessor headers =
                                MessageHeaderAccessor.getAccessor(
                                        message, StompHeaderAccessor.class);
                        if (headers == null || headers.getCommand() == null) return message;
                        StompCommand cmd = headers.getCommand();
                        String session = headers.getSessionId();
                        if (cmd == StompCommand.CONNECT || cmd == StompCommand.STOMP) {
                            Authentication user =
                                    jwt.authenticate(headers.getFirstNativeHeader("Authorization"));
                            headers.removeNativeHeader("Authorization");
                            headers.setUser(user);
                            sessions.put(session, user);
                        } else if (cmd == StompCommand.SUBSCRIBE) {
                            if (!"/user/queue/notifications".equals(headers.getDestination())
                                    || !jwt.active(sessions.get(session))) {
                                throw new IllegalArgumentException("Abonelik yetkisi yok.");
                            }
                        } else if (cmd == StompCommand.DISCONNECT) {
                            if (session != null) sessions.remove(session);
                        } else if (cmd != StompCommand.UNSUBSCRIBE) {
                            throw new IllegalArgumentException("STOMP komutuna izin verilmiyor.");
                        }
                        return message;
                    }
                });
    }

    @Override
    public void configureClientOutboundChannel(ChannelRegistration registration) {
        registration.interceptors(
                new ChannelInterceptor() {
                    @Override
                    public Message<?> preSend(Message<?> message, MessageChannel channel) {
                        SimpMessageHeaderAccessor headers =
                                MessageHeaderAccessor.getAccessor(
                                        message, SimpMessageHeaderAccessor.class);
                        if (headers != null
                                && headers.getMessageType()
                                        == org.springframework.messaging.simp.SimpMessageType
                                                .MESSAGE) {
                            String session = headers.getSessionId();
                            if (session == null || !jwt.active(sessions.get(session))) return null;
                        }
                        return message;
                    }
                });
    }
}
