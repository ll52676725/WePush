package com.fangxuele.tool.push.logic;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * <pre>
 * 监控管理器
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/5/23.
 */
public class MonitorManager {

    private static MonitorManager instance;

    private MonitorData monitorData;

    private AtomicBoolean isServerRunning = new AtomicBoolean(false);

    private MonitorManager() {
        monitorData = new MonitorData();
    }

    public static MonitorManager getInstance() {
        if (instance == null) {
            synchronized (MonitorManager.class) {
                if (instance == null) {
                    instance = new MonitorManager();
                }
            }
        }
        return instance;
    }

    /**
     * 初始化监控数据
     */
    public void initMonitor(long totalRecords) {
        monitorData.reset();
        monitorData.setTotalRecords(totalRecords);
        monitorData.setStartTime(System.currentTimeMillis());
        monitorData.setRunning(true);
    }

    /**
     * 更新推送统计
     */
    public void updateStats(long processed, long success, long fail, long delay) {
        monitorData.getProcessedRecords().addAndGet(processed);
        monitorData.getSuccessRecords().addAndGet(success);
        monitorData.getFailRecords().addAndGet(fail);
        monitorData.getTotalDelay().addAndGet(delay);
    }

    /**
     * 更新线程状态
     */
    public void updateThreadStatus(String threadName, boolean running) {
        monitorData.getThreadStatusMap().put(threadName, running);
    }

    /**
     * 推送完成
     */
    public void pushCompleted() {
        monitorData.setEndTime(System.currentTimeMillis());
        monitorData.setRunning(false);
    }

    /**
     * 获取监控统计信息
     */
    public Map<String, Object> getStats() {
        return monitorData.getStats();
    }

    /**
     * 检查服务器是否正在运行
     */
    public boolean isServerRunning() {
        return isServerRunning.get();
    }

    /**
     * 设置服务器运行状态
     */
    public void setServerRunning(boolean running) {
        isServerRunning.set(running);
    }

    /**
     * 获取监控数据
     */
    public MonitorData getMonitorData() {
        return monitorData;
    }
}
