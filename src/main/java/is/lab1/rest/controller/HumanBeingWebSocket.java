package is.lab1.rest.controller;

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.ServerEndpointConfig;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@ServerEndpoint(
    value = "/lab/ws/human-beings",
    configurator = HumanBeingWebSocket.CorsConfigurator.class
)
public class HumanBeingWebSocket {
    
    private static final Set<Session> sessions = Collections.synchronizedSet(new HashSet<>());
    
    public static class CorsConfigurator extends ServerEndpointConfig.Configurator {
        @Override
        public boolean checkOrigin(String originHeaderValue) {
            return true;
        }
    }
    
    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        System.out.println("[WebSocket] Connected: " + session.getId());
        System.out.println("[WebSocket] Origin: " + session.getRequestURI());
        
        try {
            String welcome = "{\"status\":\"CONNECTED\",\"id\":\"" + 
                           session.getId() + "\",\"clients\":\"" + 
                           sessions.size() + "\"}";
            session.getBasicRemote().sendText(welcome);
            System.out.println("[WebSocket] Sent welcome to " + session.getId());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("[WebSocket] Message from " + session.getId() + ": " + message);
    
        try {
            session.getBasicRemote().sendText("{\"echo\":\"" + message + "\"}");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        System.out.println("[WebSocket] Disconnected: " + session.getId());
    }
    
    @OnError
    public void onError(Session session, Throwable throwable) {
        System.err.println("[WebSocket] Error for " + session.getId() + ": " + throwable.getMessage());
    }
    
    public static void broadcastUpdate() {
        String message = "{\"operation\":\"UPDATE\"}";
        System.out.println("[WebSocket] Broadcasting to " + sessions.size() + " clients");
        synchronized (sessions) {
            for (Session session : sessions) {
                if (session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}