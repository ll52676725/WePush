package com.fangxuele.tool.push.web;

import com.fangxuele.tool.push.logic.MonitorManager;
import com.fangxuele.tool.push.logic.MonitorData;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * <pre>
 * 监控Web服务器
 * 提供HTTP API和Web界面，用于实时监控推送进度和统计数据
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/5/23.
 */
public class MonitorServer {

    private static final String API_PATH = "/api/stats";
    private static final String WEB_PATH = "/";

    private HttpServer server;
    private int port = 8080;
    private Executor executor = Executors.newFixedThreadPool(10);
    private MonitorManager monitorManager = MonitorManager.getInstance();

    /**
     * 启动Web服务器
     */
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext(API_PATH, new StatsHandler());
        server.createContext(WEB_PATH, new WebHandler());
        server.setExecutor(executor);
        server.start();

        monitorManager.setServerRunning(true);
        System.out.println("Monitor server started on port " + port);
    }

    /**
     * 停止Web服务器
     */
    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            monitorManager.setServerRunning(false);
            System.out.println("Monitor server stopped");
        }
    }

    /**
     * 设置服务器端口
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * 获取服务器端口
     */
    public int getPort() {
        return port;
    }

    /**
     * 监控数据API处理器
     */
    private class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // 设置跨域响应头
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

            // 处理OPTIONS请求
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, -1);
                return;
            }

            // 获取监控数据
            Map<String, Object> stats = monitorManager.getStats();
            String json = buildStatsJson(stats);

            // 发送响应
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(200, json.getBytes(StandardCharsets.UTF_8).length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(json.getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    /**
     * Web界面处理器
     */
    private class WebHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // 提供Web界面
            String html = buildWebPage();

            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, html.getBytes(StandardCharsets.UTF_8).length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(html.getBytes(StandardCharsets.UTF_8));
            }
        }
    }

    /**
     * 构建监控数据JSON
     */
    private String buildStatsJson(Map<String, Object> stats) {
        StringBuilder json = new StringBuilder();
        json.append("{");

        for (Map.Entry<String, Object> entry : stats.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            json.append("\"").append(key).append("\":");

            if (value instanceof String) {
                json.append("\"").append(value).append("\"");
            } else {
                json.append(value);
            }

            json.append(",");
        }

        if (json.length() > 1) {
            json.setLength(json.length() - 1);
        }

        json.append("}");
        return json.toString();
    }

    /**
     * 构建Web页面
     */
    private String buildWebPage() {
        return "<!DOCTYPE html>" +
                "<html lang='zh-CN'>" +
                "<head>" +
                "    <meta charset='UTF-8'>" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "    <title>WePush 实时监控</title>" +
                "    <style>" +
                "        * { margin: 0; padding: 0; box-sizing: border-box; }" +
                "        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #f5f5f5; color: #333; }" +
                "        .container { max-width: 1200px; margin: 0 auto; padding: 20px; }" +
                "        .header { background: #2c3e50; color: white; padding: 20px; border-radius: 8px; margin-bottom: 20px; }" +
                "        .header h1 { font-size: 24px; margin-bottom: 10px; }" +
                "        .header p { font-size: 14px; opacity: 0.8; }" +
                "        .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin-bottom: 20px; }" +
                "        .stat-card { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }" +
                "        .stat-card .label { font-size: 14px; color: #666; margin-bottom: 8px; }" +
                "        .stat-card .value { font-size: 32px; font-weight: bold; color: #2c3e50; }" +
                "        .stat-card.success .value { color: #27ae60; }" +
                "        .stat-card.fail .value { color: #e74c3c; }" +
                "        .progress-container { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); margin-bottom: 20px; }" +
                "        .progress-bar { width: 100%; height: 30px; background: #e0e0e0; border-radius: 15px; overflow: hidden; }" +
                "        .progress-fill { height: 100%; background: linear-gradient(90deg, #3498db, #2980b9); transition: width 0.5s ease; }" +
                "        .progress-text { margin-top: 10px; font-size: 14px; color: #666; }" +
                "        .thread-table { background: white; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); overflow: hidden; }" +
                "        .thread-table th, .thread-table td { padding: 12px; text-align: left; border-bottom: 1px solid #e0e0e0; }" +
                "        .thread-table th { background: #f8f9fa; font-weight: 600; }" +
                "        .thread-table tr:last-child td { border-bottom: none; }" +
                "        .thread-status.running { color: #27ae60; font-weight: bold; }" +
                "        .thread-status.stopped { color: #95a5a6; }" +
                "        .speed-info { background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); margin-bottom: 20px; }" +
                "        .speed-info .item { display: inline-block; margin-right: 30px; margin-bottom: 10px; }" +
                "        .speed-info .label { font-size: 14px; color: #666; display: block; }" +
                "        .speed-info .value { font-size: 20px; font-weight: bold; color: #2c3e50; }" +
                "        @media (max-width: 768px) {" +
                "            .stats-grid { grid-template-columns: 1fr; }" +
                "            .speed-info .item { display: block; margin-right: 0; }" +
                "        }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <h1>WePush 实时监控仪表盘</h1>" +
                "            <p>推送进度与统计数据实时展示</p>" +
                "        </div>" +
                "        " +
                "        <div class='stats-grid'>" +
                "            <div class='stat-card'>" +
                "                <div class='label'>总记录数</div>" +
                "                <div class='value' id='totalRecords'>0</div>" +
                "            </div>" +
                "            <div class='stat-card'>" +
                "                <div class='label'>已处理</div>" +
                "                <div class='value' id='processedRecords'>0</div>" +
                "            </div>" +
                "            <div class='stat-card success'>" +
                "                <div class='label'>成功数</div>" +
                "                <div class='value' id='successRecords'>0</div>" +
                "            </div>" +
                "            <div class='stat-card fail'>" +
                "                <div class='label'>失败数</div>" +
                "                <div class='value' id='failRecords'>0</div>" +
                "            </div>" +
                "            <div class='stat-card'>" +
                "                <div class='label'>平均延迟</div>" +
                "                <div class='value' id='averageDelay'>0 ms</div>" +
                "            </div>" +
                "        </div>" +
                "        " +
                "        <div class='progress-container'>" +
                "            <div class='progress-bar'>" +
                "                <div class='progress-fill' id='progressFill' style='width: 0%;'></div>" +
                "            </div>" +
                "            <div class='progress-text'>" +
                "                <span id='progressText'>0.00%</span> 完成 | " +
                "                <span class='success' id='successRate'>0.00%</span> 成功 | " +
                "                <span class='fail' id='failRate'>0.00%</span> 失败" +
                "            </div>" +
                "        </div>" +
                "        " +
                "        <div class='speed-info'>" +
                "            <div class='item'>" +
                "                <div class='label'>推送速度</div>" +
                "                <div class='value' id='speed'>0 msg/s</div>" +
                "            </div>" +
                "            <div class='item'>" +
                "                <div class='label'>耗时</div>" +
                "                <div class='value' id='elapsedTime'>00:00:00</div>" +
                "            </div>" +
                "            <div class='item'>" +
                "                <div class='label'>剩余时间</div>" +
                "                <div class='value' id='remainingTime'>00:00:00</div>" +
                "            </div>" +
                "            <div class='item'>" +
                "                <div class='label'>线程总数</div>" +
                "                <div class='value' id='threadCount'>0</div>" +
                "            </div>" +
                "            <div class='item'>" +
                "                <div class='label'>活跃线程</div>" +
                "                <div class='value' id='activeThreads'>0</div>" +
                "            </div>" +
                "        </div>" +
                "        " +
                "        <div class='thread-table'>" +
                "            <table width='100%'>" +
                "                <thead>" +
                "                    <tr>" +
                "                        <th>线程名称</th>" +
                "                        <th>状态</th>" +
                "                    </tr>" +
                "                </thead>" +
                "                <tbody id='threadTableBody'>" +
                "                    <tr><td colspan='2' style='text-align: center; color: #999;'>暂无线程数据</td></tr>" +
                "                </tbody>" +
                "            </table>" +
                "        </div>" +
                "    </div>" +
                "    " +
                "    <script>" +
                "        // 定期更新数据" +
                "        setInterval(updateStats, 1000);" +
                "        " +
                "        function updateStats() {" +
                "            fetch('/api/stats')" +
                "                .then(response => response.json())" +
                "                .then(data => {" +
                "                    // 更新统计数据" +
                "                    document.getElementById('totalRecords').textContent = data.totalRecords || 0;" +
                "                    document.getElementById('processedRecords').textContent = data.processedRecords || 0;" +
                "                    document.getElementById('successRecords').textContent = data.successRecords || 0;" +
                "                    document.getElementById('failRecords').textContent = data.failRecords || 0;" +
                "                    document.getElementById('averageDelay').textContent = (data.averageDelay || 0).toFixed(2) + ' ms';" +
                "                    " +
                "                    // 更新进度" +
                "                    const progress = data.progress || 0;" +
                "                    document.getElementById('progressFill').style.width = progress + '%';" +
                "                    document.getElementById('progressText').textContent = progress.toFixed(2) + '%';" +
                "                    " +
                "                    // 更新成功率和失败率" +
                "                    document.getElementById('successRate').textContent = (data.successRate || 0).toFixed(2) + '%';" +
                "                    document.getElementById('failRate').textContent = (data.failRate || 0).toFixed(2) + '%';" +
                "                    " +
                "                    // 更新速度和时间" +
                "                    document.getElementById('speed').textContent = (data.speed || 0).toFixed(2) + ' msg/s';" +
                "                    document.getElementById('elapsedTime').textContent = data.elapsedTime || '00:00:00';" +
                "                    document.getElementById('remainingTime').textContent = data.remainingTime || '00:00:00';" +
                "                    " +
                "                    // 更新线程数据" +
                "                    const threadCount = data.threadCount || 0;" +
                "                    const activeThreads = data.activeThreads || 0;" +
                "                    document.getElementById('threadCount').textContent = threadCount;" +
                "                    document.getElementById('activeThreads').textContent = activeThreads;" +
                "                    " +
                "                    // 更新线程状态表格" +
                "                    const threadTableBody = document.getElementById('threadTableBody');" +
                "                    threadTableBody.innerHTML = '';" +
                "                    " +
                "                    if (threadCount > 0) {" +
                "                        // 这里应该从服务器获取线程状态数据" +
                "                        // 由于当前API没有返回线程状态列表，暂时显示简化信息" +
                "                        for (let i = 0; i < threadCount; i++) {" +
                "                            const tr = document.createElement('tr');" +
                "                            const td1 = document.createElement('td');" +
                "                            td1.textContent = 'T-' + i;" +
                "                            const td2 = document.createElement('td');" +
                "                            td2.className = 'thread-status running';" +
                "                            td2.textContent = '运行中';" +
                "                            tr.appendChild(td1);" +
                "                            tr.appendChild(td2);" +
                "                            threadTableBody.appendChild(tr);" +
                "                        }" +
                "                    } else {" +
                "                        const tr = document.createElement('tr');" +
                "                        const td = document.createElement('td');" +
                "                        td.colSpan = 2;" +
                "                        td.style.textAlign = 'center';" +
                "                        td.style.color = '#999';" +
                "                        td.textContent = '暂无线程数据';" +
                "                        tr.appendChild(td);" +
                "                        threadTableBody.appendChild(tr);" +
                "                    }" +
                "                })" +
                "                .catch(error => console.error('更新数据失败:', error));" +
                "        }" +
                "        " +
                "        // 初始化更新" +
                "        updateStats();" +
                "    </script>" +
                "</body>" +
                "</html>";
    }
}