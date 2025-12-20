package com.fangxuele.tool.push.util;

import java.awt.Color;
import com.fangxuele.tool.push.logic.PushData;
import com.fangxuele.tool.push.ui.form.MonitorForm;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 嵌入式Web服务器，用于提供实时监控仪表盘的Web界面
 *
 * @author AI Assistant
 * @since 2025/05/20
 */
public class WebServer {
    private static Server server;
    private static final int DEFAULT_PORT = 8080;

    /**
     * 启动Web服务器
     *
     * @return 启动是否成功
     */
    public static boolean start() {
        return start(DEFAULT_PORT);
    }

    /**
     * 启动Web服务器
     *
     * @param port 端口号
     * @return 启动是否成功
     */
    public static boolean start(int port) {
        try {
            server = new Server(port);
            ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
            context.setContextPath("/");
            server.setHandler(context);

            // 添加监控数据Servlet
            context.addServlet(new ServletHolder(new MonitorServlet()), "/monitor");
            context.addServlet(new ServletHolder(new MonitorDataServlet()), "/monitor/data");
            context.addServlet(new ServletHolder(new IndexServlet()), "/");

            server.start();

            // 更新UI状态
            MonitorForm.getInstance().getWebServerStatusLabel().setText("状态: 运行中 (端口 " + port + ")");
            MonitorForm.getInstance().getWebServerStatusLabel().setForeground(new Color(0, 153, 0));
            MonitorForm.getInstance().getStartWebServerButton().setEnabled(false);
            MonitorForm.getInstance().getStopWebServerButton().setEnabled(true);

            ConsoleUtil.consoleWithLog("Web服务器已启动，访问地址: http://localhost:" + port);
            MonitorForm.getInstance().getMonitorLogTextArea().append("Web服务器已启动，访问地址: http://localhost:" + port + "\n");

            return true;
        } catch (Exception e) {
            ConsoleUtil.consoleWithLog("Web服务器启动失败: " + e.getMessage());
            MonitorForm.getInstance().getMonitorLogTextArea().append("Web服务器启动失败: " + e.getMessage() + "\n");
            return false;
        }
    }

    /**
     * 停止Web服务器
     *
     * @return 停止是否成功
     */
    public static boolean stop() {
        try {
            if (server != null && server.isRunning()) {
                server.stop();
                server.join();
            }

            // 更新UI状态
            MonitorForm.getInstance().getWebServerStatusLabel().setText("状态: 未启动");
            MonitorForm.getInstance().getWebServerStatusLabel().setForeground(new Color(255, 0, 0));
            MonitorForm.getInstance().getStartWebServerButton().setEnabled(true);
            MonitorForm.getInstance().getStopWebServerButton().setEnabled(false);

            ConsoleUtil.consoleWithLog("Web服务器已停止");
            MonitorForm.getInstance().getMonitorLogTextArea().append("Web服务器已停止\n");

            return true;
        } catch (Exception e) {
            ConsoleUtil.consoleWithLog("Web服务器停止失败: " + e.getMessage());
            MonitorForm.getInstance().getMonitorLogTextArea().append("Web服务器停止失败: " + e.getMessage() + "\n");
            return false;
        }
    }

    /**
     * 主页Servlet
     */
    private static class IndexServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            resp.setContentType("text/html;charset=UTF-8");
            PrintWriter out = resp.getWriter();
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>WePush 实时监控</title>");
            out.println("<script src='https://cdn.jsdelivr.net/npm/chart.js'></script>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }");
            out.println(".container { max-width: 1200px; margin: 0 auto; background: white; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }");
            out.println("h1 { color: #333; text-align: center; }");
            out.println(".stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin: 20px 0; }");
            out.println(".stat-card { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px; border-radius: 8px; text-align: center; }");
            out.println(".stat-card h3 { margin: 0; font-size: 1.2em; }");
            out.println(".stat-card p { font-size: 2em; margin: 10px 0 0; }");
            out.println(".chart-container { margin: 30px 0; padding: 20px; background: #f9f9f9; border-radius: 8px; }");
            out.println("canvas { max-height: 400px; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='container'>");
            out.println("<h1>WePush 实时监控仪表盘</h1>");
            out.println("<div class='stats-grid'>");
            out.println("<div class='stat-card'><h3>总记录数</h3><p id='total-records'>0</p></div>");
            out.println("<div class='stat-card'><h3>已处理</h3><p id='processed-records'>0</p></div>");
            out.println("<div class='stat-card'><h3>成功</h3><p id='success-records'>0</p></div>");
            out.println("<div class='stat-card'><h3>失败</h3><p id='fail-records'>0</p></div>");
            out.println("<div class='stat-card'><h3>成功率</h3><p id='success-rate'>0%</p></div>");
            out.println("<div class='stat-card'><h3>平均速度</h3><p id='avg-speed'>0条/秒</p></div>");
            out.println("</div>");
            out.println("<div class='chart-container'><canvas id='progressChart'></canvas></div>");
            out.println("<div class='chart-container'><canvas id='successFailChart'></canvas></div>");
            out.println("</div>");
            out.println("<script>");
            out.println("function updateData() {");
            out.println("  fetch('/monitor/data')");
            out.println("    .then(response => response.json())");
            out.println("    .then(data => {");
            out.println("      document.getElementById('total-records').textContent = data.totalRecords;");
            out.println("      document.getElementById('processed-records').textContent = data.processedRecords;");
            out.println("      document.getElementById('success-records').textContent = data.successRecords;");
            out.println("      document.getElementById('fail-records').textContent = data.failRecords;");
            out.println("      document.getElementById('success-rate').textContent = data.successRate.toFixed(2) + '%';");
            out.println("      document.getElementById('avg-speed').textContent = data.avgSpeed.toFixed(2) + '条/秒';");
            out.println("      updateCharts(data);");
            out.println("    });");
            out.println("}");
            out.println("function updateCharts(data) {");
            out.println("  if (window.progressChart) {");
            out.println("    window.progressChart.data.datasets[0].data = [data.processedRecords, data.totalRecords - data.processedRecords];");
            out.println("    window.progressChart.update();");
            out.println("  } else {");
            out.println("    const ctx1 = document.getElementById('progressChart').getContext('2d');");
            out.println("    window.progressChart = new Chart(ctx1, {");
            out.println("      type: 'doughnut',");
            out.println("      data: {");
            out.println("        labels: ['已处理', '待处理'],");
            out.println("        datasets: [{ data: [data.processedRecords, data.totalRecords - data.processedRecords], backgroundColor: ['#4CAF50', '#FFC107'] }]");
            out.println("      },");
            out.println("      options: { responsive: true, title: { display: true, text: '推送进度' } }");
            out.println("    });");
            out.println("  }");
            out.println("  if (window.successFailChart) {");
            out.println("    window.successFailChart.data.datasets[0].data = [data.successRecords, data.failRecords];");
            out.println("    window.successFailChart.update();");
            out.println("  } else {");
            out.println("    const ctx2 = document.getElementById('successFailChart').getContext('2d');");
            out.println("    window.successFailChart = new Chart(ctx2, {");
            out.println("      type: 'bar',");
            out.println("      data: {");
            out.println("        labels: ['成功', '失败'],");
            out.println("        datasets: [{ label: '推送结果', data: [data.successRecords, data.failRecords], backgroundColor: ['#4CAF50', '#F44336'] }]");
            out.println("      },");
            out.println("      options: { responsive: true, title: { display: true, text: '推送结果统计' } }");
            out.println("    });");
            out.println("  }");
            out.println("}");
            out.println("setInterval(updateData, 1000);");
            out.println("updateData();");
            out.println("</script>");
            out.println("</body>");
            out.println("</html>");
            out.flush();
        }
    }

    /**
     * 监控数据Servlet
     */
    private static class MonitorServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            resp.sendRedirect("/");
        }
    }

    /**
     * 监控数据API Servlet
     */
    private static class MonitorDataServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            resp.setContentType("application/json;charset=UTF-8");
            PrintWriter out = resp.getWriter();

            long totalRecords = PushData.totalRecords;
            long processedRecords = PushData.processedRecords.longValue();
            long successRecords = PushData.successRecords.longValue();
            long failRecords = PushData.failRecords.longValue();
            double successRate = processedRecords > 0 ? (double) successRecords / processedRecords * 100 : 0;
            double avgSpeed = 0;

            if (PushData.startTime > 0 && processedRecords > 0) {
                long elapsed = System.currentTimeMillis() - PushData.startTime;
                avgSpeed = (double) processedRecords / (elapsed / 1000.0);
            }

            String json = String.format(
                "{\"totalRecords\":%d,\"processedRecords\":%d,\"successRecords\":%d,\"failRecords\":%d,\"successRate\":%f,\"avgSpeed\":%f}",
                totalRecords, processedRecords, successRecords, failRecords, successRate, avgSpeed
            );

            out.println(json);
            out.flush();
        }
    }
}
