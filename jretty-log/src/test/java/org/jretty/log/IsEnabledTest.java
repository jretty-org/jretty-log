package org.jretty.log;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

/**
 * 各后端 isWarnEnabled/isErrorEnabled 的委托正确性
 * （修复前：接口缺失该方法，log4j shim 的 Category.isWarnEnabled 误委托 isInfoEnabled，
 *  JrettyCommonsLog/JrettySlf4jLog 恒返回 true）
 */
public class IsEnabledTest {

    @Test
    public void testConsoleLoggerGlobalLevelGate() {
        ConsoleLogger log = new ConsoleLogger("enabled.console");
        // 默认globalLevel=DEBUG：info/warn/error均开启
        assertTrue(log.isDebugEnabled());
        assertTrue(log.isWarnEnabled());
        assertTrue(log.isErrorEnabled());

        ConsoleAppender.setGlobalLevel("ERROR");
        try {
            assertFalse(log.isTraceEnabled());
            assertFalse(log.isDebugEnabled());
            assertFalse(log.isInfoEnabled());
            assertFalse(log.isWarnEnabled());
            assertTrue(log.isErrorEnabled());
        } finally {
            ConsoleAppender.setGlobalLevel("DEBUG");
        }
    }

    @Test
    public void testJdk14LoggerWarnErrorEnabled() {
        Jdk14Logger log = new Jdk14Logger(IsEnabledTest.class.getName() + ".jdk14enabled");
        java.util.logging.Logger nativeLog = log.log;
        java.util.logging.Level old = nativeLog.getLevel();
        try {
            nativeLog.setLevel(java.util.logging.Level.WARNING);
            assertFalse(log.isInfoEnabled());
            assertTrue(log.isWarnEnabled());
            assertTrue(log.isErrorEnabled());

            nativeLog.setLevel(java.util.logging.Level.SEVERE);
            assertFalse(log.isWarnEnabled());
            assertTrue(log.isErrorEnabled());
        } finally {
            if (old != null) {
                nativeLog.setLevel(old);
            } else {
                nativeLog.setLevel(null);
            }
        }
    }

    @Test
    public void testLog4jLoggerWarnErrorEnabled() {
        Log4jLogger log = new Log4jLogger(IsEnabledTest.class.getName() + ".log4jenabled");
        org.apache.log4j.Logger nativeLog = log.getLogger();
        org.apache.log4j.Level old = nativeLog.getLevel();
        try {
            nativeLog.setLevel(org.apache.log4j.Level.ALL);
            assertTrue(log.isInfoEnabled());
            assertTrue(log.isWarnEnabled());
            assertTrue(log.isErrorEnabled());

            nativeLog.setLevel(org.apache.log4j.Level.ERROR);
            assertFalse(log.isInfoEnabled());
            assertFalse(log.isWarnEnabled());
            assertTrue(log.isErrorEnabled());
        } finally {
            if (old != null) {
                nativeLog.setLevel(old);
            } else {
                nativeLog.setLevel(null);
            }
        }
    }

    @Test
    public void testLogbackLoggerWarnErrorEnabled() {
        LogbackLogger log = new LogbackLogger(IsEnabledTest.class.getName() + ".lb.enabled");
        ch.qos.logback.classic.Logger nativeLog = (ch.qos.logback.classic.Logger) log.getLogger();
        ch.qos.logback.classic.Level old = nativeLog.getLevel();
        try {
            nativeLog.setLevel(ch.qos.logback.classic.Level.WARN);
            assertFalse(log.isInfoEnabled());
            assertTrue(log.isWarnEnabled());
            assertTrue(log.isErrorEnabled());

            nativeLog.setLevel(ch.qos.logback.classic.Level.OFF);
            assertFalse(log.isWarnEnabled());
            assertFalse(log.isErrorEnabled());
        } finally {
            nativeLog.setLevel(old);
        }
    }

    @Test
    public void testWrapperThresholdGate() {
        Log4jLogger jlog = new Log4jLogger(IsEnabledTest.class.getName() + ".wrap.enabled");
        LoggerWrapper w = new LoggerWrapper(jlog);
        jlog.getLogger().setLevel(org.apache.log4j.Level.ALL);

        Level old = LogFactory.LogManager.getThreshold();
        try {
            LogFactory.LogManager.setThreshold(Level.ERROR);
            assertFalse(w.isTraceEnabled());
            assertFalse(w.isDebugEnabled());
            assertFalse(w.isInfoEnabled());
            assertFalse(w.isWarnEnabled());
            assertTrue(w.isErrorEnabled());
        } finally {
            LogFactory.LogManager.setThreshold(old);
        }
    }

    @Test
    public void testLogbackCallerDataRespectsCallerFQCN() {
        LogbackLogger log = new LogbackLogger(IsEnabledTest.class.getName() + ".lb.caller");
        ch.qos.logback.classic.Logger nativeLog = (ch.qos.logback.classic.Logger) log.getLogger();
        ListAppender la = new ListAppender();
        la.start();
        nativeLog.setAdditive(false);
        nativeLog.addAppender(la);
        nativeLog.setLevel(ch.qos.logback.classic.Level.TRACE);
        try {
            // 直接调用log()并传入调用方FQCN：修复前参数被忽略（硬编码LoggerWrapper FQCN）
            log.log(IsEnabledTest.class.getName(), Level.WARN, null, "caller fqcn test");
            assertTrue(la.events.size() > 0);
            StackTraceElement[] cd = la.callerData.get(0);
            assertTrue("caller data should be computed", cd.length > 0);
            // 传入的FQCN是本测试类，logback以它为边界，caller帧应是其调用者（JUnit反射帧）；
            // 修复前边界是LoggerWrapper（不在栈中），caller data为空或为NA占位
            String caller = cd[0].getClassName();
            assertTrue("unexpected caller: " + cd[0],
                    !caller.equals("?") && !caller.startsWith("org.jretty.log.")
                            && !caller.startsWith("ch.qos.logback"));
        } finally {
            nativeLog.detachAppender(la);
            la.stop();
        }
    }

    @Test
    public void testLogbackCallerDataThroughWrapper() {
        LogbackLogger lblog = new LogbackLogger(IsEnabledTest.class.getName() + ".lb.caller2");
        ch.qos.logback.classic.Logger nativeLog = (ch.qos.logback.classic.Logger) lblog.getLogger();
        ListAppender la = new ListAppender();
        la.start();
        nativeLog.setAdditive(false);
        nativeLog.addAppender(la);
        nativeLog.setLevel(ch.qos.logback.classic.Level.TRACE);
        try {
            LoggerWrapper w = new LoggerWrapper(lblog);
            w.warn("wrapper caller test");
            assertTrue(la.events.size() > 0);
            StackTraceElement[] cd = la.callerData.get(0);
            assertTrue(cd.length > 0);
            // 门面(logger wrapper)之后的帧才是用户代码，这里应精确报告测试方法自身
            assertEquals(IsEnabledTest.class.getName(), cd[0].getClassName());
        } finally {
            nativeLog.detachAppender(la);
            la.stop();
        }
    }

    /** logback事件收集器 */
    private static class ListAppender extends ch.qos.logback.core.AppenderBase<ch.qos.logback.classic.spi.ILoggingEvent> {
        final List<ch.qos.logback.classic.spi.ILoggingEvent> events =
                new ArrayList<ch.qos.logback.classic.spi.ILoggingEvent>();
        final List<StackTraceElement[]> callerData = new ArrayList<StackTraceElement[]>();
        protected void append(ch.qos.logback.classic.spi.ILoggingEvent eventObject) {
            events.add(eventObject);
            // caller data是惰性计算的，必须在append时（栈仍含完整调用链）强制计算；
            // 留到测试线程稍后取用会拿到测试线程自己的栈
            callerData.add(eventObject.getCallerData());
        }
    }
}
