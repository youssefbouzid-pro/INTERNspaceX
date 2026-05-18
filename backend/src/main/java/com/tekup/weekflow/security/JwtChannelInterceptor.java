package com.tekup.weekflow.security;

import com.tekup.weekflow.model.User;
import com.tekup.weekflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String auth = accessor.getFirstNativeHeader("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                String token = auth.substring(7);
                String userId = jwtService.extractUserId(token);
                if (userId != null) {
                    userRepository.findById(userId).ifPresent(user -> {
                        if (jwtService.isTokenValid(token, user)) {
                            accessor.setUser(new StompPrincipal(user.getId()));
                            SecurityContextHolder.getContext().setAuthentication(
                                    new UsernamePasswordAuthenticationToken(
                                            new WeekFlowUserDetails(user), null, List.of()));
                        }
                    });
                }
            }
        }
        return message;
    }

    public record StompPrincipal(String name) implements java.security.Principal {
        @Override
        public String getName() {
            return name;
        }
    }
}
