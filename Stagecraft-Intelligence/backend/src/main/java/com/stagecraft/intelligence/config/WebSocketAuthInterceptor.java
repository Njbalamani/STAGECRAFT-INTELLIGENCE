package com.stagecraft.intelligence.config;

import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        StompCommand command = accessor.getCommand();
        if (StompCommand.CONNECT.equals(command)) {
            String header = accessor.getFirstNativeHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) {
                throw new MessagingException("Missing STOMP authorization token");
            }
            try {
                JwtPrincipal principal = jwtService.parseToken(header.substring(7));
                accessor.setUser(new StompUser(principal.email()));
                if (accessor.getSessionAttributes() != null) {
                    accessor.getSessionAttributes().put("tenantId", principal.tenantId());
                }
            } catch (Exception ex) {
                throw new MessagingException("Invalid STOMP authorization token", ex);
            }
        } else if (StompCommand.SUBSCRIBE.equals(command)) {
            String destination = accessor.getDestination();
            Object tenantId = accessor.getSessionAttributes() == null
                    ? null : accessor.getSessionAttributes().get("tenantId");
            if (destination != null && destination.startsWith("/topic/tenant/")
                    && (tenantId == null || !destination.contains("/topic/tenant/" + tenantId + "/"))) {
                throw new MessagingException("Cross-tenant subscription rejected");
            }
        }
        return message;
    }

    private record StompUser(String name) implements Principal {
        @Override
        public String getName() {
            return name;
        }
    }
}
