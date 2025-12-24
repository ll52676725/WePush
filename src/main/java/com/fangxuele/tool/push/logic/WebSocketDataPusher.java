package com.fangxuele.tool.push.logic;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * WebSocket数据推送器，用于定期推送实时监控数据
 */
public class WebSocketDataPusher {

    private static WebSocketDataPusher instance;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private WebSocketServer webSocketServer;
    private boolean running = false;

    private WebSocketDataPusher() {}

    public static WebSocketDataPusher getInstance() {
        if (instance == null) {
            synchronized (WebSocketDataPusher.class) {
                if (instance == null) {
                    instance = new WebSocketDataPusher();
                }
            }
        }
        return instance;
    }

    /**
     * 启动数据推送器
     * @param port WebSocket服务器端口
     */
    public void start(int port) {
        if (running) {
            return;
        }

        webSocketServer = WebSocketServer.getInstance(port);
        webSocketServer.start();

        // 每1秒推送一次数据
        scheduler.scheduleAtFixedRate(() -> {
            if (webSocketServer.getConnectionCount() > 0) {
                String data = getRealTimeData();
                webSocketServer.sendToAll(data);
            }
        }, 0, 1, TimeUnit.SECONDS);

        running = true;
        System.out.println("WebSocket data pusher started on port " + port);
    }

    /**
     * 停止数据推送器
     */
    public void stop() {
        if (!running) {
            return;
        }

        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }

        try {
            webSocketServer.stop();
        } catch (Exception e) {
            e.printStackTrace();
        }

        running = false;
        System.out.println("WebSocket data pusher stopped");
    }

    /**
     * 获取实时监控数据
     * @return 实时监控数据的JSON字符串
     */
    private String getRealTimeData() {
        JSONObject data = new JSONObject();

        // 推送统计数据
        data.put("totalSuccessCount", PushData.getTotalSuccessCount());
        data.put("totalFailCount", PushData.getTotalFailCount());
        data.put("totalCount", PushData.getTotalCount());
        data.put("successRate", PushData.getSuccessRate());

        // 延迟数据
        data.put("averageLatency", PushData.getAverageLatency());
        data.put("maxLatency", PushData.getMaxLatency());
        data.put("minLatency", PushData.getMinLatency());

        // 处理速度
        data.put("processSpeed", PushData.getProcessSpeed());

        // 最近的100个延迟记录
        data.put("recentLatencies", PushData.getRecentLatencies());

        return JSON.toJSONString(data);
    }

    public boolean isRunning() {
        return running;
    }
}