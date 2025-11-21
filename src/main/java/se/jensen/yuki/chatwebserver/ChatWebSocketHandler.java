package se.jensen.yuki.chatwebserver;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {
    private final TcpBridge tcpBridge;

    public ChatWebSocketHandler(TcpBridge tcpBridge) {
        this.tcpBridge = tcpBridge;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        tcpBridge.registerSession(session);
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        tcpBridge.sendToTcp(message.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        tcpBridge.unregisterHandler(session);
    }
}
