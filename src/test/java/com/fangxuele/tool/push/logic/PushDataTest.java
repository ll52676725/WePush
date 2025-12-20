package com.fangxuele.tool.push.logic;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PushData类的单元测试
 *
 * @author AI Assistant
 * @since 2024/9/20
 */
public class PushDataTest {

    @Before
    public void setUp() {
        // 在每个测试方法前重置数据
        PushData.reset();
    }

    @After
    public void tearDown() {
        // 在每个测试方法后清理数据
        PushData.reset();
    }

    @Test
    public void testReset() {
        // 设置一些测试数据
        PushData.increaseSuccess();
        PushData.increaseFail();
        PushData.increaseProcessed();
        
        // 调用重置方法
        PushData.reset();
        
        // 验证重置后的数据
        assertEquals(0, PushData.successRecords.intValue());
        assertEquals(0, PushData.failRecords.intValue());
        assertEquals(0, PushData.processedRecords.intValue());
        assertTrue(PushData.running);
        assertEquals(0, PushData.threadCount);
    }

    @Test
    public void testIncreaseMethods() {
        // 初始值应该为0
        assertEquals(0, PushData.successRecords.intValue());
        assertEquals(0, PushData.failRecords.intValue());
        assertEquals(0, PushData.processedRecords.intValue());
        
        // 调用增加方法
        PushData.increaseSuccess();
        PushData.increaseSuccess();
        PushData.increaseFail();
        PushData.increaseProcessed();
        PushData.increaseProcessed();
        PushData.increaseProcessed();
        
        // 验证增加后的值
        assertEquals(2, PushData.successRecords.intValue());
        assertEquals(1, PushData.failRecords.intValue());
        assertEquals(3, PushData.processedRecords.intValue());
    }

    @Test
    public void testDataStructures() {
        // 验证数据结构初始化
        assertNotNull(PushData.allUser);
        assertNotNull(PushData.toSendList);
        assertNotNull(PushData.sendSuccessList);
        assertNotNull(PushData.sendFailList);
        assertNotNull(PushData.toSendConcurrentLinkedQueue);
        assertNotNull(PushData.activeThreadConcurrentLinkedQueue);
        assertNotNull(PushData.threadStatusMap);
        
        // 初始时列表应该为空
        assertTrue(PushData.allUser.isEmpty());
        assertTrue(PushData.toSendList.isEmpty());
        assertTrue(PushData.sendSuccessList.isEmpty());
        assertTrue(PushData.sendFailList.isEmpty());
        assertTrue(PushData.toSendConcurrentLinkedQueue.isEmpty());
        assertTrue(PushData.activeThreadConcurrentLinkedQueue.isEmpty());
        assertTrue(PushData.threadStatusMap.isEmpty());
    }
}
