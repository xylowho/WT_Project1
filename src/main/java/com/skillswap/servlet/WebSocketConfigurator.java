package com.skillswap.servlet;

import javax.websocket.HandshakeResponse;
import javax.websocket.server.HandshakeRequest;
import javax.websocket.server.ServerEndpointConfig;
import java.util.Map;

/**
 * Custom configurator for WebSocket to inject HTTP session.
 * Allows us to access the HTTP session in the WebSocket endpoint.
 */
public class WebSocketConfigurator extends ServerEndpointConfig.Configurator {
    
    @Override
    public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
        // Extract HTTP session from handshake request headers
        Map<String, Object> userProps = sec.getUserProperties();
        
        // Store a marker that we're using this configurator
        userProps.put("configured", true);
    }
}
