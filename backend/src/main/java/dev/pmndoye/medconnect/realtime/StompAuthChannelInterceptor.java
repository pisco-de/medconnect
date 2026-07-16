package dev.pmndoye.medconnect.realtime;

import dev.pmndoye.medconnect.auth.JwtService;
import dev.pmndoye.medconnect.auth.User;
import dev.pmndoye.medconnect.auth.UserRepository;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Authenticates the STOMP CONNECT frame with a JWT and authorizes SUBSCRIBE/SEND to an
 * appointment's destinations only for its doctor or patient.
 */
@Component
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private static final Pattern APPOINTMENT_ID = Pattern.compile("/appointments/([0-9a-fA-F-]{36})");

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ChatService chatService;

    public StompAuthChannelInterceptor(JwtService jwtService, UserRepository userRepository, ChatService chatService) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.chatService = chatService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        switch (accessor.getCommand()) {
            case CONNECT -> authenticate(accessor);
            case SUBSCRIBE, SEND -> authorize(accessor);
            default -> {
            }
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtService.isValid(token)) {
                User user = userRepository.findByEmail(jwtService.extractUsername(token)).orElse(null);
                if (user != null) {
                    accessor.setUser(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
                }
            }
        }
        if (accessor.getUser() == null) {
            throw new MessagingException("Unauthorized: valid JWT required to connect");
        }
    }

    private void authorize(StompHeaderAccessor accessor) {
        UUID appointmentId = extractAppointmentId(accessor.getDestination());
        if (appointmentId == null) {
            return; // not an appointment-scoped destination
        }
        User user = currentUser(accessor);
        if (user == null || !chatService.isParty(appointmentId, user.getId())) {
            throw new MessagingException("Forbidden: not a party of this appointment");
        }
    }

    private static User currentUser(StompHeaderAccessor accessor) {
        Principal principal = accessor.getUser();
        if (principal instanceof Authentication auth && auth.getPrincipal() instanceof User user) {
            return user;
        }
        return null;
    }

    private static UUID extractAppointmentId(String destination) {
        if (destination == null) {
            return null;
        }
        Matcher matcher = APPOINTMENT_ID.matcher(destination);
        return matcher.find() ? UUID.fromString(matcher.group(1)) : null;
    }
}
