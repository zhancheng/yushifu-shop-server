package com.jemmy.framework.component.message;

import com.jemmy.framework.component.websocket.WebSocket;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

@Component
@ServerEndpoint(value = "/WebSocket/Message")
public class MessageWebSocketServer extends WebSocket {

}
