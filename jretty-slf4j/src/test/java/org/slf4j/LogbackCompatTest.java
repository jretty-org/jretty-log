package org.slf4j;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

/**
 * 类路径同时存在本模块（复刻org.slf4j）与logback-classic时的行为约束：
 * LogbackLogger后端依赖"官方slf4j-api+logback绑定"的共存模式才能工作；
 * 在复刻模式下（org.slf4j.LoggerFactory硬编码返回JrettySlf4jLogFactory），
 * 修复前构造LogbackLogger会无限递归直到StackOverflowError，
 * 修复后快速失败并给出明确的ClassCastException。
 */
public class LogbackCompatTest {

    @Test
    public void testNoInfiniteRecursionWithLogbackOnClasspath() {
        try {
            new org.jretty.log.LogbackLogger(LogbackCompatTest.class.getName() + ".repl").warn("hello");
            fail("LogbackLogger must not work under the replica-slf4j classpath (should fail fast)");
        } catch (Throwable t) {
            // 首次类加载时CCE发生在static块触发的初始化横幅日志里，包成ExceptionInInitializerError
            assertTrue("expected ClassCastException but got: " + t,
                    t instanceof ClassCastException
                            || (t instanceof ExceptionInInitializerError
                                    && t.getCause() instanceof ClassCastException));
        }
    }
}
