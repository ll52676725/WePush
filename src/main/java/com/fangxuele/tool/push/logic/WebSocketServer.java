package com.fangxuele.tool.push.logic;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * WebSocket服务器类，用于推送实时监控数据到Web界面
 */
public class WebSocketServer extends WebSocketServer {

    private static WebSocketServer instance;
    private final Set<WebSocket> connections = Collections.synchronizedSet(new HashSet<>());

    private WebSocketServer(int port) {
        super(new InetSocketAddress(port));
    }

    public static WebSocketServer getInstance(int port) {
        if (instance == null) {
            synchronized (WebSocketServer.class) {
                if (instance == null) {
                    instance = new WebSocketServer(port);
                }
            }
        }
        return instance;
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        connections.add(conn);
        System.out.println("New connection: " + conn.getRemoteSocketAddress());
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        connections.remove(conn);
        System.out.println("Connection closed: " + conn.getRemoteSocketAddress() + ", reason: " + reason);
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        // 处理客户端消息（如果需要）
        System.out.println("Received message from " + conn.getRemoteSocketAddress() + ": " + message);
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        ex.printStackTrace();
        if (conn != null) {
            connections.remove(conn);
        }
    }

    @Override
    public void onStart() {
        System.out.println("WebSocket server started on port " + getPort());
        setConnectionLostTimeout(0);
    }

    /**
     * 向所有连接的客户端发送消息
     * @param message 要发送的消息
     */
    public void sendToAll(String message) {
        synchronized (connections) {
            for (WebSocket conn : connections) {
                conn.send(message);
            }
        }
    }

    /**
     * 获取当前连接的客户端数量
     * @return 连接的客户端数量
     */
    public int getConnectionCount() {
        return connections.size();
    }
}