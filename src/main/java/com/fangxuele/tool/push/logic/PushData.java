package com.fangxuele.tool.push.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/**
 * <pre>
 * 推送数据 报表相关等使用
 * </pre>
 *
 * @author <a href="https://github.com/rememberber">RememBerBer</a>
 * @since 2017/6/19.
 */
public class PushData {

    /**
     * 导入的用户
     */
    public static List<String[]> allUser = Collections.synchronizedList(new ArrayList<>());

    /**
     * 总记录数
     */
    static long totalRecords;

    /**
     * (异步发送)已处理数
     */
    public static LongAdder processedRecords = new LongAdder();

    /**
     * 发送成功数
     */
    public static LongAdder successRecords = new LongAdder();

    /**
     * 发送失败数
     */
    public static LongAdder failRecords = new LongAdder();

    /**
     * 准备发送的列表
     */
    public static List<String[]> toSendList;

    /**
     * 线程安全队列，非阻塞，用于存放待发送的消息，多线程消费该队列
     */
    public static ConcurrentLinkedQueue<String[]> toSendConcurrentLinkedQueue = new ConcurrentLinkedQueue<>();

    /**
     * 线程安全队列，非阻塞，用于存放活跃的线程名称
     */
    public static ConcurrentLinkedQueue<String> activeThreadConcurrentLinkedQueue = new ConcurrentLinkedQueue<>();

    /**
     * 线程状态Map,key:线程名称，value:true运行，false停止
     */
    public static Map<String, Boolean> threadStatusMap = new HashMap<>(100);

    /**
     * 准备发送的数量
     */
    public static final AtomicInteger TO_SEND_COUNT = new AtomicInteger();

    /**
     * 发送成功的列表
     */
    public static List<String[]> sendSuccessList;

    /**
     * 发送失败的列表
     */
    public static List<String[]> sendFailList;

    /**
     * 停止标志
     */
    public volatile static boolean running = false;

    /**
     * 计划任务执行中标志
     */
    public static boolean scheduling = false;

    /**
     * 固定频率计划任务执行中
     */
    public static boolean fixRateScheduling = false;

    /**
     * 线程总数
     */
    public static int threadCount;

    /**
     * 已处理数+1
     */
    public static void increaseProcessed() {
        processedRecords.add(1);
    }

    /**
     * 成功数+1
     */
    public static void increaseSuccess() {
        successRecords.add(1);
    }

    /**
     * 失败数+1
     */
    public static void increaseFail() {
        failRecords.add(1);
    }

    /**
     * 开始时间
     */
    public static long startTime = 0;

    /**
     * 结束时间
     */
    public static long endTime = 0;

    /**
     * 总延迟时间（所有请求的延迟之和）
     */
    public static LongAdder totalLatency = new LongAdder();

    /**
     * 最大延迟时间
     */
    public static long maxLatency = 0;

    /**
     * 最小延迟时间
     */
    public static long minLatency = Long.MAX_VALUE;

    /**
     * 平均延迟时间
     */
    public static double avgLatency = 0;

    /**
     * 最近的延迟时间记录（用于实时监控）
     */
    public static ConcurrentLinkedQueue<Long> recentLatencies = new ConcurrentLinkedQueue<>();

    /**
     * 记录延迟时间
     */
    public static void recordLatency(long latency) {
        totalLatency.add(latency);
        recentLatencies.add(latency);
        if (latency > maxLatency) {
            maxLatency = latency;
        }
        if (latency < minLatency) {
            minLatency = latency;
        }
        // 保持最近的100个延迟记录
        if (recentLatencies.size() > 100) {
            recentLatencies.poll();
        }
    }

    /**
     * 计算平均延迟
     */
    public static void calculateAvgLatency() {
        long processed = processedRecords.sum();
        if (processed > 0) {
            avgLatency = totalLatency.sum() / (double) processed;
        }
    }

    /**
     * 重置推送数据
     */
    static void reset() {
        running = true;
        processedRecords.reset();
        successRecords.reset();
        failRecords.reset();
        threadCount = 0;
        toSendList = Collections.synchronizedList(new LinkedList<>());
        toSendConcurrentLinkedQueue = new ConcurrentLinkedQueue<>();
        activeThreadConcurrentLinkedQueue = new ConcurrentLinkedQueue<>();
        threadStatusMap = new HashMap<>(100);
        sendSuccessList = Collections.synchronizedList(new LinkedList<>());
        sendFailList = Collections.synchronizedList(new LinkedList<>());
        startTime = 0;
        endTime = 0;
        totalLatency.reset();
        maxLatency = 0;
        minLatency = Long.MAX_VALUE;
        avgLatency = 0;
        recentLatencies.clear();
    }

    /**
     * 获取总成功数
     * @return 总成功数
     */
    public static long getTotalSuccessCount() {
        return successRecords.sum();
    }

    /**
     * 获取总失败数
     * @return 总失败数
     */
    public static long getTotalFailCount() {
        return failRecords.sum();
    }

    /**
     * 获取总处理数
     * @return 总处理数
     */
    public static long getTotalCount() {
        return processedRecords.sum();
    }

    /**
     * 获取成功率
     * @return 成功率（0-100）
     */
    public static double getSuccessRate() {
        long total = processedRecords.sum();
        if (total == 0) {
            return 0;
        }
        return (successRecords.sum() / (double) total) * 100;
    }

    /**
     * 获取平均延迟
     * @return 平均延迟（毫秒）
     */
    public static double getAverageLatency() {
        calculateAvgLatency();
        return avgLatency;
    }

    /**
     * 获取最大延迟
     * @return 最大延迟（毫秒）
     */
    public static long getMaxLatency() {
        return maxLatency;
    }

    /**
     * 获取最小延迟
     * @return 最小延迟（毫秒）
     */
    public static long getMinLatency() {
        return minLatency == Long.MAX_VALUE ? 0 : minLatency;
    }

    /**
     * 获取处理速度（条/秒）
     * @return 处理速度
     */
    public static double getProcessSpeed() {
        if (startTime == 0 || processedRecords.sum() == 0) {
            return 0;
        }
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - startTime;
        if (elapsedTime == 0) {
            return 0;
        }
        return (processedRecords.sum() / (double) elapsedTime) * 1000;
    }

    /**
     * 获取最近的延迟记录
     * @return 最近的延迟记录列表
     */
    public static List<Long> getRecentLatencies() {
        return new ArrayList<>(recentLatencies);
    }

}
