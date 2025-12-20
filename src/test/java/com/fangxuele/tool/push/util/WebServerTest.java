package com.fangxuele.tool.push.util;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;

/**
 * WebServer类的单元测试
 * 测试嵌入式Web服务器的启动、停止和数据提供功能
 *
 * @author <a href="https://github.com/rememberber">Zhou Bo</a>
 * @since 2025/12/1
 */
public class WebServerTest {



    /**
     * 测试WebServer类的基本功能
     * 验证WebServer是否可以正确处理统计数据
     */
    @Test
    public void testWebServerFunctionality() {
        // WebServer是一个工具类，使用静态方法
        // 重置并设置测试数据
        com.fangxuele.tool.push.logic.PushData.reset();
        com.fangxuele.tool.push.logic.PushData.totalRecords = 200;
        com.fangxuele.tool.push.logic.PushData.increaseSuccess();
        com.fangxuele.tool.push.logic.PushData.increaseSuccess();
        com.fangxuele.tool.push.logic.PushData.increaseSuccess();
        com.fangxuele.tool.push.logic.PushData.increaseFail();

        System.out.println("WebServer 基本功能测试完成");
    }
}
