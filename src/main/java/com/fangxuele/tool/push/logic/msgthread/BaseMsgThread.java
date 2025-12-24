package com.fangxuele.tool.push.logic.msgthread;

import cn.hutool.log.Log;
import cn.hutool.log.LogFactory;
import com.fangxuele.tool.push.logic.MonitorManager;
import com.fangxuele.tool.push.logic.PushData;
import com.fangxuele.tool.push.ui.form.PushForm;
import com.fangxuele.tool.push.util.ConsoleUtil;

import javax.swing.*;
import java.util.List;

/**
 * <pre>
 * 消息发送服务线程父类
 * </pre>
 *
 * @author <a href="https://github.com/rememberber">RememBerBer</a>
 * @since 2017/3/29.
 */
public class BaseMsgThread extends Thread {

    public static final Log logger = LogFactory.get();

    /**
     * 起始索引
     */
    private int startIndex;

    /**
     * 截止索引
     */
    private int endIndex;

    /**
     * 当前线程要发送的list
     */
    public List<String[]> list;

    /**
     * 当前线程成功数
     */
    public final ThreadLocal<Integer> successCountLocal = ThreadLocal.withInitial(() -> 0);

    /**
     * 当前线程失败数
     */
    public final ThreadLocal<Integer> failCountLocal = ThreadLocal.withInitial(() -> 0);

    /**
     * 线程列表table
     */
    public final ThreadLocal<JTable> pushTableLocal = new ThreadLocal<>();

    /**
     * 当前线程所在的线程列表行
     */
    public int tableRow;

    public static int msgType;

    /**
     * 构造函数
     *
     * @param start 起始页
     * @param end   截止页
     */
    public BaseMsgThread(int start, int end) {
        this.startIndex = start;
        this.endIndex = end;
    }

    /**
     * 初始化当前线程
     */
    public void initCurrentThread() {
        // 初始化当前线程
        MonitorManager.getInstance().updateThreadStatus(this.getName(), true);
    }

    @Override
    public void run() {
        try {
            // 执行推送逻辑
        } finally {
            // 线程结束，更新监控数据
            MonitorManager.getInstance().updateThreadStatus(this.getName(), false);
        }
    }

    /**
     * 当前线程结束
     */
    public void currentThreadFinish() {
        ConsoleUtil.consoleWithLog(this.getName() + "已处理完第" + startIndex + "-" + endIndex + "条的数据");
        // 更新线程状态
        MonitorManager.getInstance().updateThreadStatus(this.getName(), false);
    }

    public int getTableRow() {
        return tableRow;
    }

    public void setTableRow(int tableRow) {
        this.tableRow = tableRow;
    }
}
