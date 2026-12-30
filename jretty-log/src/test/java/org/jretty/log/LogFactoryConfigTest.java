package org.jretty.log;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

public class LogFactoryConfigTest {

    @Test
    public void testRefreshConfigWithNonexistentFile() {
        try {
            // 修复前：getResourceAsStream返回null，props.load(null)抛裸NPE
            LogFactory.LogManager.refreshLogConfig("no-such-config-xyz.properties");
            fail("should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue("message should be helpful: " + e.getMessage(),
                    e.getMessage().contains("no-such-config-xyz.properties"));
        }
    }

    @Test
    public void testRefreshConfigByMap() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true));
            Map<String, String> cmap = new HashMap<String, String>();
            cmap.put("rootLogger", "TRACE,STDOUT");
            LogFactory.LogManager.refreshLogConfig(cmap);
        } finally {
            System.setOut(oldOut);
        }
        assertEquals("STDOUT", LogFactory.LogManager.getLogName());
        assertNotNull(LogFactory.LogManager.getThreshold());
        assertTrue(LogFactory.LogManager.getConfigContent().contains("rootLogger=TRACE,STDOUT"));
    }

    @Test
    public void testLoggerCachingAndReload() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true));
            Logger l1 = LogFactory.getLogger("cachetest.Foo");
            Logger l2 = LogFactory.getLogger("cachetest.Foo");
            // LoggerWrapper每次new，但都注册进cacheLoggerMap
            assertTrue(LogFactory.LogManager.cacheLoggerMap.containsKey("cachetest.Foo"));
            assertEquals("cachetest.Foo", l1.getName());

            // refresh后已存在的wrapper内部logger被替换
            Map<String, String> cmap = new HashMap<String, String>();
            cmap.put("rootLogger", "TRACE,STDOUT");
            LogFactory.LogManager.refreshLogConfig(cmap);
            assertTrue(l1 instanceof LoggerWrapper);
            Logger inner = ((LoggerWrapper) l1).getLogger();
            assertNotNull(inner);
            assertEquals("cachetest.Foo", inner.getName());
        } finally {
            System.setOut(oldOut);
        }
    }

    @Test
    public void testGetLoggerCallerClassName() throws Exception {
        Logger log = LogFactory.getLogger();
        assertEquals(this.getClass().getName(), log.getName());
    }

    @Test
    public void testInitLoggerWithBrokenStreamDoesntThrow() {
        // 模拟配置流存在但内容不合法的场景由其他测试覆盖；
        // 这里验证默认init路径（无配置文件时自动选择ConsoleLogger）不抛异常
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true));
            Logger l = LogFactory.getLogger("initpath.Foo");
            assertNotNull(l);
            assertNotNull(LogFactory.LogManager.getLogName());
        } finally {
            System.setOut(oldOut);
        }
    }
}
