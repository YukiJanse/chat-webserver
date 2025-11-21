package se.jensen.yuki.chatwebserver;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class TcpBridge {
    private PrintWriter tcpOut;
    private BufferedReader tcpIn;

    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();

    @PostConstruct
    public void init() throws Exception {
        try (Socket tcpSocket = new Socket("localhost", 5555)) {
            tcpOut = new PrintWriter(tcpSocket.getOutputStream(), true);
            tcpIn = new BufferedReader(new InputStreamReader(tcpSocket.getInputStream()));

            new Thread(() -> {
                String lines;
                try {
                    while ((lines = tcpIn.readLine()) != null) {
                        broadcastToWeb(lines);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }).start();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void registerSession(WebSocketSession session) {
        sessions.add(session);
    }

    private void broadcastToWeb(String msg) {
        for (WebSocketSession s : sessions) {
            try {
                if (s.isOpen()) {
                    s.sendMessage(new TextMessage(msg));
                }
            } catch (IOException ignored) {
            }
        }
    }

    public void sendToTcp(String payload) {
        tcpOut.println(payload);
    }

    public void unregisterHandler(WebSocketSession session) {
        sessions.remove(session);
    }
}
