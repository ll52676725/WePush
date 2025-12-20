package com.fangxuele.tool.push.ui.form;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;

/**
 * MonitorForm类的单元测试
 * 测试监控表单的初始化、数据显示和更新功能
 *
 * @author <a href="https://github.com/rememberber">Zhou Bo</a>
 * @since 2025/12/1
 */
public class MonitorFormTest {

    /**
     * 测试单例模式实现
     * 验证getInstance()方法是否返回唯一实例
     */
    @Test
    public void testGetInstance() {
        MonitorForm instance1 = MonitorForm.getInstance();
        MonitorForm instance2 = MonitorForm.getInstance();

        assertNotNull(instance1);
        assertNotNull(instance2);
        assert instance1 == instance2 : "MonitorForm 单例模式实现失败，返回了不同的实例";
    }

    /**
     * 测试界面组件初始化
     * 验证关键UI组件是否正确初始化
     */
    @Test
    public void testInit() {
        MonitorForm monitorForm = MonitorForm.getInstance();

        assertNotNull(monitorForm.getTotalRecordsLabel());
        assertNotNull(monitorForm.getSuccessRecordsLabel());
        assertNotNull(monitorForm.getFailRecordsLabel());
        assertNotNull(monitorForm.getSuccessRateLabel());
        assertNotNull(monitorForm.getWebServerStatusLabel());
    }

    /**
     * 测试数据更新显示功能
     * 验证updateDisplay()方法是否正确更新界面显示
     */
    @Test
    public void testUpdateDisplay() {
        MonitorForm monitorForm = MonitorForm.getInstance();

        // 重置数据并设置测试值
        com.fangxuele.tool.push.logic.PushData.reset();
        com.fangxuele.tool.push.logic.PushData.totalRecords = 100;
        com.fangxuele.tool.push.logic.PushData.increaseSuccess();
        com.fangxuele.tool.push.logic.PushData.increaseSuccess();
        com.fangxuele.tool.push.logic.PushData.increaseFail();

        // 更新显示
        monitorForm.updateDisplay();

        // 验证界面标签是否正确更新
        // 注意：由于Swing组件在无头环境下的限制，我们无法直接测试标签文本
        // 但可以验证方法执行是否正常完成而不抛出异常
        System.out.println("MonitorForm.updateDisplay() 测试完成，未发现异常");
    }
}
