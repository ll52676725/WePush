package com.fangxuele.tool.push.ui.form;

import com.fangxuele.tool.push.logic.MonitorManager;
import com.fangxuele.tool.push.web.MonitorServer;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;
import com.intellij.uiDesigner.core.Spacer;
import lombok.Getter;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/**
 * <pre>
 * 监控仪表盘
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/5/23.
 */
@Getter
public class MonitorForm {

    private JPanel monitorPanel;
    private JProgressBar totalProgressBar;
    private JLabel totalRecordsLabel;
    private JLabel processedRecordsLabel;
    private JLabel successRecordsLabel;
    private JLabel failRecordsLabel;
    private JLabel successRateLabel;
    private JLabel failRateLabel;
    private JLabel speedLabel;
    private JLabel elapsedTimeLabel;
    private JLabel remainingTimeLabel;
    private JLabel threadCountLabel;
    private JLabel activeThreadsLabel;
    private JLabel averageDelayLabel;
    private JTable threadStatusTable;
    private JButton startServerButton;
    private JButton stopServerButton;
    private JLabel serverStatusLabel;
    private JTextField serverPortField;

    private static MonitorForm instance;

    private MonitorManager monitorManager = MonitorManager.getInstance();
    private MonitorServer monitorServer = new MonitorServer();
    private Timer updateTimer;

    private MonitorForm() {
        initUI();
        initTimer();
        initListeners();
    }

    public static MonitorForm getInstance() {
        if (instance == null) {
            instance = new MonitorForm();
        }
        return instance;
    }

    /**
     * 初始化UI
     */
    private void initUI() {
        // 初始化表格
        String[] headerNames = {"线程名称", "状态"};
        DefaultTableModel tableModel = new DefaultTableModel(null, headerNames);
        threadStatusTable.setModel(tableModel);

        DefaultTableCellRenderer hr = (DefaultTableCellRenderer) threadStatusTable.getTableHeader()
                .getDefaultRenderer();
        hr.setHorizontalAlignment(DefaultTableCellRenderer.LEFT);

        // 初始化服务器状态
        updateServerStatus();
    }

    /**
     * 初始化定时器
     */
    private void initTimer() {
        updateTimer = new Timer();
        updateTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updateMonitorData();
            }
        }, 0, 1000);
    }

    /**
     * 初始化监听器
     */
    private void initListeners() {
        startServerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startServer();
            }
        });

        stopServerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopServer();
            }
        });
    }

    /**
     * 更新监控数据
     */
    private void updateMonitorData() {
        Map<String, Object> stats = monitorManager.getStats();

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 更新统计信息
                totalRecordsLabel.setText(String.valueOf(stats.get("totalRecords")));
                processedRecordsLabel.setText(String.valueOf(stats.get("processedRecords")));
                successRecordsLabel.setText(String.valueOf(stats.get("successRecords")));
                failRecordsLabel.setText(String.valueOf(stats.get("failRecords")));

                double successRate = (double) stats.get("successRate");
                double failRate = (double) stats.get("failRate");
                double progress = (double) stats.get("progress");
                double averageDelay = (double) stats.get("averageDelay");

                successRateLabel.setText(String.format("%.2f%%", successRate));
                failRateLabel.setText(String.format("%.2f%%", failRate));
                averageDelayLabel.setText(String.format("%.2f ms", averageDelay));

                totalProgressBar.setValue((int) progress);
                totalProgressBar.setString(String.format("%.2f%%", progress));

                // 更新速度和时间
                if (stats.containsKey("speed")) {
                    double speed = (double) stats.get("speed");
                    speedLabel.setText(String.format("%.2f msg/s", speed));
                } else {
                    speedLabel.setText("0 msg/s");
                }

                if (stats.containsKey("elapsedTime")) {
                    long elapsed = (long) stats.get("elapsedTime");
                    elapsedTimeLabel.setText(formatTime(elapsed));
                } else {
                    elapsedTimeLabel.setText("00:00:00");
                }

                if (stats.containsKey("remainingTime")) {
                    long remaining = (long) stats.get("remainingTime");
                    remainingTimeLabel.setText(formatTime(remaining));
                } else {
                    remainingTimeLabel.setText("00:00:00");
                }

                // 更新线程信息
                int threadCount = (int) stats.get("threadCount");
                int activeThreads = (int) stats.get("activeThreads");

                threadCountLabel.setText(String.valueOf(threadCount));
                activeThreadsLabel.setText(String.valueOf(activeThreads));

                // 更新线程状态表格
                updateThreadStatusTable();
            }
        });
    }

    /**
     * 更新线程状态表格
     */
    private void updateThreadStatusTable() {
        DefaultTableModel tableModel = (DefaultTableModel) threadStatusTable.getModel();
        tableModel.setRowCount(0);

        Map<String, Boolean> threadStatusMap = monitorManager.getMonitorData().getThreadStatusMap();
        for (Map.Entry<String, Boolean> entry : threadStatusMap.entrySet()) {
            Object[] row = new Object[2];
            row[0] = entry.getKey();
            row[1] = entry.getValue() ? "运行中" : "已停止";
            tableModel.addRow(row);
        }
    }

    /**
     * 格式化时间
     */
    private String formatTime(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;

        seconds %= 60;
        minutes %= 60;

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    /**
     * 启动Web服务器
     */
    private void startServer() {
        try {
            int port = Integer.parseInt(serverPortField.getText());
            monitorServer.setPort(port);
            monitorServer.start();
            updateServerStatus();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(monitorPanel, "请输入有效的端口号", "错误", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(monitorPanel, "启动服务器失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 停止Web服务器
     */
    private void stopServer() {
        monitorServer.stop();
        updateServerStatus();
    }

    /**
     * 更新服务器状态
     */
    private void updateServerStatus() {
        boolean running = monitorManager.isServerRunning();
        serverStatusLabel.setText(running ? "运行中" : "已停止");
        serverStatusLabel.setForeground(running ? Color.GREEN : Color.RED);
        startServerButton.setEnabled(!running);
        stopServerButton.setEnabled(running);
        serverPortField.setEnabled(!running);
    }

    /**
     * 初始化监控
     */
    public void initMonitor(long totalRecords) {
        monitorManager.initMonitor(totalRecords);
    }

    /**
     * 更新推送统计
     */
    public void updateStats(long processed, long success, long fail) {
        monitorManager.updateStats(processed, success, fail, 0);
    }

    /**
     * 更新推送统计（带延迟）
     */
    public void updateStats(long processed, long success, long fail, long delay) {
        monitorManager.updateStats(processed, success, fail, delay);
    }

    /**
     * 更新线程状态
     */
    public void updateThreadStatus(String threadName, boolean running) {
        monitorManager.updateThreadStatus(threadName, running);
    }

    /**
     * 推送完成
     */
    public void pushCompleted() {
        monitorManager.pushCompleted();
    }

    { // GUI initializer generated by IntelliJ IDEA GUI Designer
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     */
    private void $$$setupUI$$$() {
        monitorPanel = new JPanel();
        monitorPanel.setLayout(new GridLayoutManager(1, 1, new Insets(10, 10, 10, 10), -1, -1));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new GridLayoutManager(2, 1, new Insets(0, 0, 0, 0), -1, -1));
        monitorPanel.add(panel1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new GridLayoutManager(3, 2, new Insets(0, 0, 0, 0), -1, -1));
        panel1.add(panel2, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel3 = new JPanel();
        panel3.setLayout(new GridLayoutManager(2, 5, new Insets(0, 0, 0, 0), -1, -1));
        panel2.add(panel3, new GridConstraints(0, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label1 = new JLabel();
        label1.setText("总记录数:");
        panel3.add(label1, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        totalRecordsLabel = new JLabel();
        totalRecordsLabel.setText("0");
        panel3.add(totalRecordsLabel, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label2 = new JLabel();
        label2.setText("已处理:");
        panel3.add(label2, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        processedRecordsLabel = new JLabel();
        processedRecordsLabel.setText("0");
        panel3.add(processedRecordsLabel, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer1 = new Spacer();
        panel3.add(spacer1, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final JLabel label3 = new JLabel();
        label3.setText("成功数:");
        panel3.add(label3, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        successRecordsLabel = new JLabel();
        successRecordsLabel.setText("0");
        panel3.add(successRecordsLabel, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label4 = new JLabel();
        label4.setText("失败数:");
        panel3.add(label4, new GridConstraints(1, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        failRecordsLabel = new JLabel();
        failRecordsLabel.setText("0");
        panel3.add(failRecordsLabel, new GridConstraints(1, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel4 = new JPanel();
        panel4.setLayout(new GridLayoutManager(2, 5, new Insets(0, 0, 0, 0), -1, -1));
        panel2.add(panel4, new GridConstraints(1, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label5 = new JLabel();
        label5.setText("成功率:");
        panel4.add(label5, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        successRateLabel = new JLabel();
        successRateLabel.setText("0.00%");
        panel4.add(successRateLabel, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label6 = new JLabel();
        label6.setText("失败率:");
        panel4.add(label6, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        failRateLabel = new JLabel();
        failRateLabel.setText("0.00%");
        panel4.add(failRateLabel, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer2 = new Spacer();
        panel4.add(spacer2, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final JLabel label7 = new JLabel();
        label7.setText("速度:");
        panel4.add(label7, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        speedLabel = new JLabel();
        speedLabel.setText("0 msg/s");
        panel4.add(speedLabel, new GridConstraints(1, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label8 = new JLabel();
        label8.setText("耗时:");
        panel4.add(label8, new GridConstraints(1, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        elapsedTimeLabel = new JLabel();
        elapsedTimeLabel.setText("00:00:00");
        panel4.add(elapsedTimeLabel, new GridConstraints(1, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label13 = new JLabel();
        label13.setText("平均延迟:");
        panel4.add(label13, new GridConstraints(1, 4, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        averageDelayLabel = new JLabel();
        averageDelayLabel.setText("0.00 ms");
        panel4.add(averageDelayLabel, new GridConstraints(1, 5, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel5 = new JPanel();
        panel5.setLayout(new GridLayoutManager(1, 5, new Insets(0, 0, 0, 0), -1, -1));
        panel2.add(panel5, new GridConstraints(2, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label9 = new JLabel();
        label9.setText("剩余时间:");
        panel5.add(label9, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        remainingTimeLabel = new JLabel();
        remainingTimeLabel.setText("00:00:00");
        panel5.add(remainingTimeLabel, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label10 = new JLabel();
        label10.setText("线程总数:");
        panel5.add(label10, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        threadCountLabel = new JLabel();
        threadCountLabel.setText("0");
        panel5.add(threadCountLabel, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final Spacer spacer3 = new Spacer();
        panel5.add(spacer3, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, 1, null, null, null, 0, false));
        final JScrollPane scrollPane1 = new JScrollPane();
        panel1.add(scrollPane1, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, new Dimension(200, 200), null, 0, false));
        threadStatusTable = new JTable();
        scrollPane1.setViewportView(threadStatusTable);
        totalProgressBar = new JProgressBar();
        totalProgressBar.setStringPainted(true);
        totalProgressBar.setString("0.00%");
        totalProgressBar.setMaximum(100);
        panel2.add(totalProgressBar, new GridConstraints(0, 0, 1, 2, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JPanel panel6 = new JPanel();
        panel6.setLayout(new GridLayoutManager(1, 4, new Insets(0, 0, 0, 0), -1, -1));
        monitorPanel.add(panel6, new GridConstraints(1, 0, 1, 1, GridConstraints.ANCHOR_CENTER, GridConstraints.FILL_BOTH, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JLabel label11 = new JLabel();
        label11.setText("服务器状态:");
        panel6.add(label11, new GridConstraints(0, 0, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        serverStatusLabel = new JLabel();
        serverStatusLabel.setText("已停止");
        panel6.add(serverStatusLabel, new GridConstraints(0, 1, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        final JLabel label12 = new JLabel();
        label12.setText("端口:");
        panel6.add(label12, new GridConstraints(0, 2, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_NONE, GridConstraints.SIZEPOLICY_FIXED, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        serverPortField = new JTextField();
        serverPortField.setText("8080");
        panel6.add(serverPortField, new GridConstraints(0, 3, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_WANT_GROW, GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(100, -1), null, 0, false));
        startServerButton = new JButton();
        startServerButton.setText("启动服务器");
        panel6.add(startServerButton, new GridConstraints(0, 4, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        stopServerButton = new JButton();
        stopServerButton.setText("停止服务器");
        panel6.add(stopServerButton, new GridConstraints(0, 5, 1, 1, GridConstraints.ANCHOR_WEST, GridConstraints.FILL_HORIZONTAL, GridConstraints.SIZEPOLICY_CAN_SHRINK | GridConstraints.SIZEPOLICY_CAN_GROW, GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
    }
}