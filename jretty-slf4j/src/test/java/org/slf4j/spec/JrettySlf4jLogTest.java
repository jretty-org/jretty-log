package org.slf4j.spec;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.Test;

/**
 * JrettySlf4jLog 修复验证：
 * 1. 单参格式化必须走 MessageFormatter.format(format, arg)（末尾Throwable按异常处理）
 * 2. isWarnEnabled/isErrorEnabled 真实委托底层
 * 3. LoggerFactory 按名字缓存同一实例
 */
public class JrettySlf4jLogTest {

    @Test
    public void testSingleArgThrowableExtracted() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true));
            JrettySlf4jLog slog = new JrettySlf4jLog(new org.jretty.log.ConsoleLogger(
                    JrettySlf4jLogTest.class.getName() + ".singlearg"));
            slog.info("Failed for {}", new RuntimeException("boom"));
        } finally {
            System.setOut(oldOut);
        }
        String out = buf.toString();
        // 修复前：异常被toString进消息体且堆栈丢失 → 输出"Failed for java.lang.RuntimeException: boom"且无堆栈
        assertFalse("exception should not be concatenated into message: " + out,
                out.contains("Failed for java.lang.RuntimeException"));
        // 修复后：消息保持占位符，异常作为throwable附加，打印堆栈
        assertTrue(out.contains("Failed for {}"));
        assertTrue("stack trace should be printed", out.contains("at org.slf4j.spec.JrettySlf4jLog"));
    }

    @Test
    public void testSingleArgFormattingStillWorks() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true));
            JrettySlf4jLog slog = new JrettySlf4jLog(new org.jretty.log.ConsoleLogger(
                    JrettySlf4jLogTest.class.getName() + ".singlearg2"));
            slog.info("val={}", 42);
            slog.warn("a={},b={}", 1);
        } finally {
            System.setOut(oldOut);
        }
        String out = buf.toString();
        assertTrue(out.contains("val=42"));
        assertTrue(out.contains("a=1,b={}"));
    }

    @Test
    public void testIsWarnIsErrorDelegate() {
        org.jretty.log.Logger wrapper = org.jretty.log.LogFactory.getLogger(
                JrettySlf4jLogTest.class.getName() + ".delegate");
        JrettySlf4jLog slog = new JrettySlf4jLog(wrapper);
        org.jretty.log.Level old = org.jretty.log.LogFactory.LogManager.getThreshold();
        try {
            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.ERROR);
            // 修复前：两个方法恒返回true
            assertFalse(slog.isWarnEnabled());
            assertTrue(slog.isErrorEnabled());
        } finally {
            org.jretty.log.LogFactory.LogManager.setThreshold(old);
        }
    }

    @Test
    public void testFactoryCachesByName() {
        org.slf4j.Logger l1 = org.slf4j.LoggerFactory.getLogger(JrettySlf4jLogTest.class.getName() + ".cache");
        org.slf4j.Logger l2 = org.slf4j.LoggerFactory.getLogger(JrettySlf4jLogTest.class.getName() + ".cache");
        // 修复前：每次getLogger都new新包装器，同一名字拿到不同实例
        assertSame(l1, l2);
        assertNotNull(l1.getName());
    }
}
