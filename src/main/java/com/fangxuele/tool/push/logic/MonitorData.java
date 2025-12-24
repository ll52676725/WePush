package com.fangxuele.tool.push.logic;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * <pre>
 * 监控数据模型
 * </pre>
 *
 * @author AI Assistant
 * @since 2024/5/23.
 */
public class MonitorData {

    /**
     * 总记录数
     */
    private long totalRecords;

    /**
     * 已处理数
     */
    private AtomicLong processedRecords = new AtomicLong(0);

    /**
     * 成功数
     */
    private AtomicLong successRecords = new AtomicLong(0);

    /**
     * 失败数
     */
    private AtomicLong failRecords = new AtomicLong(0);

    /**
     * 开始时间
     */
    private long startTime = 0;

    /**
     * 结束时间
     */
    private long endTime = 0;

    /**
     * 推送状态
     */
    private boolean running = false;

    /**
     * 线程状态Map
     */
    private Map<String, Boolean> threadStatusMap = new HashMap<>();

    /**
     * 总延迟
     */
    private AtomicLong totalDelay = new AtomicLong(0);

    /**
     * 重置监控数据
     */
    public void reset() {
        totalRecords = 0;
        processedRecords.set(0);
        successRecords.set(0);
        failRecords.set(0);
        totalDelay.set(0);
        startTime = 0;
        endTime = 0;
        running = false;
        threadStatusMap.clear();
    }

    /**
     * 获取推送统计信息
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecords", totalRecords);
        stats.put("processedRecords", processedRecords.get());
        stats.put("successRecords", successRecords.get());
        stats.put("failRecords", failRecords.get());
        stats.put("totalDelay", totalDelay.get());
        stats.put("startTime", startTime);
        stats.put("endTime", endTime);
        stats.put("running", running);
        stats.put("threadCount", threadStatusMap.size());
        stats.put("activeThreads", threadStatusMap.values().stream().filter(Boolean::booleanValue).count());
        stats.put("successRate", totalRecords > 0 ? (double) successRecords.get() / totalRecords * 100 : 0);
        stats.put("failRate", totalRecords > 0 ? (double) failRecords.get() / totalRecords * 100 : 0);
        stats.put("progress", totalRecords > 0 ? (double) processedRecords.get() / totalRecords * 100 : 0);
        stats.put("averageDelay", processedRecords.get() > 0 ? (double) totalDelay.get() / processedRecords.get() : 0);

        long currentTime = System.currentTimeMillis();
        if (startTime > 0 && running) {
            long elapsed = currentTime - startTime;
            stats.put("elapsedTime", elapsed);
            if (processedRecords.get() > 0) {
                double speed = (double) processedRecords.get() / elapsed * 1000;
                stats.put("speed", speed);
                long remainingTime = (long) ((totalRecords - processedRecords.get()) / speed * 1000);
                stats.put("remainingTime", remainingTime);
            }
        }

        return stats;
    }

    // Getters and Setters
    public long getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(long totalRecords) {
        this.totalRecords = totalRecords;
    }

    public AtomicLong getProcessedRecords() {
        return processedRecords;
    }

    public AtomicLong getSuccessRecords() {
        return successRecords;
    }

    public AtomicLong getFailRecords() {
        return failRecords;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public Map<String, Boolean> getThreadStatusMap() {
        return threadStatusMap;
    }

    public void setThreadStatusMap(Map<String, Boolean> threadStatusMap) {
        this.threadStatusMap = threadStatusMap;
    }

    public AtomicLong getTotalDelay() {
        return totalDelay;
    }
}
