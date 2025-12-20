package com.fangxuele.tool.push.logic;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * PushData类的单元测试
 * 测试数据统计、重置、计数等核心功能
 *
 * @author <a href="https://github.com/rememberber">Zhou Bo</a>
 * @since 2025/12/1
 */
public class PushDataTest {

    /**
     * 测试数据重置功能
     * 验证重置后所有统计数据是否正确归零
     */
    @Test
    public void testReset() {
        // 先修改一些数据
        PushData.successRecords.increment();
        PushData.failRecords.increment();
        PushData.processedRecords.increment();
        PushData.totalRecords = 100;

        // 执行重置
        PushData.reset();

        // 验证重置结果
        assertEquals(0, PushData.successRecords.sum());
        assertEquals(0, PushData.failRecords.sum());
        assertEquals(0, PushData.processedRecords.sum());
        assertEquals(0, PushData.totalRecords);
        assertTrue(PushData.allUser.isEmpty());
    }

    /**
     * 测试成功记录计数功能
     * 验证increaseSuccess()方法是否正确增加成功记录数
     */
    @Test
    public void testIncreaseSuccess() {
        PushData.reset();
        long initial = PushData.successRecords.sum();

        PushData.increaseSuccess();
        PushData.increaseSuccess();

        assertEquals(initial + 2, PushData.successRecords.sum());
    }

    /**
     * 测试失败记录计数功能
     * 验证increaseFail()方法是否正确增加失败记录数
     */
    @Test
    public void testIncreaseFail() {
        PushData.reset();
        long initial = PushData.failRecords.sum();

        PushData.increaseFail();
        PushData.increaseFail();
        PushData.increaseFail();

        assertEquals(initial + 3, PushData.failRecords.sum());
    }

    /**
     * 测试处理记录计数功能
     * 验证increaseProcessed()方法是否正确增加处理记录数
     */
    @Test
    public void testIncreaseProcessed() {
        PushData.reset();
        long initial = PushData.processedRecords.sum();

        PushData.increaseProcessed();

        assertEquals(initial + 1, PushData.processedRecords.sum());
    }

    /**
     * 测试总记录数设置功能
     * 验证totalRecords字段是否正确设置和获取
     */
    @Test
    public void testTotalRecords() {
        PushData.reset();
        PushData.totalRecords = 500;

        assertEquals(500, PushData.totalRecords);
    }
}