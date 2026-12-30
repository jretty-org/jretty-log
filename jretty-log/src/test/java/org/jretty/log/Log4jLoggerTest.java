package org.jretty.log;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.AppenderSkeleton;
import org.apache.log4j.Level;
import org.apache.log4j.spi.LoggingEvent;
import org.junit.Test;

/**
 * 直接针对Log4jLogger的测试（修复log()丢弃msgParams、transient字段、null消息NPE）
 */
public class Log4jLoggerTest {

    /** 收集log4j事件的假Appender */
    private static class CollectAppender extends AppenderSkeleton {
        final List<LoggingEvent> events = new ArrayList<LoggingEvent>();

        protected void append(LoggingEvent event) {
            events.add(event);
        }

        public void close() {
        }

        public boolean requiresLayout() {
            return false;
        }
    }

    private static CollectAppender attach(Log4jLogger jlog) {
        CollectAppender appender = new CollectAppender();
        org.apache.log4j.Logger nativeLogger = jlog.getLogger();
        nativeLogger.setAdditivity(false);
        nativeLogger.removeAllAppenders();
        nativeLogger.addAppender(appender);
        nativeLogger.setLevel(Level.ALL);
        return appender;
    }

    @Test
    public void testLogMethodFormatsMsgParams() {
        Log4jLogger jlog = new Log4jLogger(Log4jLoggerTest.class.getName() + ".params");
        CollectAppender appender = attach(jlog);

        // 修复前：log()忽略msgParams，输出字面量"val={}"
        jlog.log("x.y.Z", org.jretty.log.Level.INFO, null, "val={}", 42);
        jlog.log("x.y.Z", org.jretty.log.Level.FATAL, null, "code={},msg={}", 500, "boom");

        assertEquals(2, appender.events.size());
        assertEquals("val=42", appender.events.get(0).getRenderedMessage());
        assertEquals("code=500,msg=boom", appender.events.get(1).getRenderedMessage());
        // 级别映射
        assertEquals(Level.INFO, appender.events.get(0).getLevel());
        assertEquals(Level.FATAL, appender.events.get(1).getLevel());
    }

    @Test
    public void testNullMessageNoNPE() {
        // 经由LoggerWrapper的变参调用与直接log()调用，null消息不能抛NPE
        // （重载解析会把2参null消息解析到info(Throwable, Object)，但两种解析结果
        // 都应在修复后正常工作）
        Log4jLogger jlog = new Log4jLogger(Log4jLoggerTest.class.getName() + ".nullmsg");
        LoggerWrapper wrapper = new LoggerWrapper(jlog);
        CollectAppender appender = attach(jlog);

        wrapper.info((Object) null, "p");
        wrapper.warn((Object) null, "p");
        wrapper.debug((Object) null, "p");
        wrapper.error((Object) null, "p");
        wrapper.trace((Object) null, "p");
        // 确定性回归点：log()路径的null消息，修复前message.toString()直接NPE
        jlog.log("x.y.Z", org.jretty.log.Level.WARN, null, null, "p");

        assertEquals(6, appender.events.size());
    }

    @Test
    public void testExceptionWithNullMessage() {
        Log4jLogger jlog = new Log4jLogger(Log4jLoggerTest.class.getName() + ".exc");
        CollectAppender appender = attach(jlog);
        Exception ex = new IllegalStateException("boom");
        jlog.info(ex, (Object) null);
        jlog.warn(ex, (Object) null, "p");
        assertEquals(2, appender.events.size());
        assertEquals(ex, appender.events.get(0).getThrowableInformation().getThrowable());
    }

    @Test
    public void testThresholdGateByWrapper() {
        // LoggerWrapper层面的全局threshold控制
        LogFactory.LogManager.setThreshold(org.jretty.log.Level.ERROR);
        try {
            Log4jLogger jlog = new Log4jLogger(Log4jLoggerTest.class.getName() + ".threshold");
            LoggerWrapper wrapper = new LoggerWrapper(jlog);
            CollectAppender appender = attach(jlog);
            wrapper.info("should not appear");
            wrapper.error("should appear");
            assertEquals(1, appender.events.size());
            assertEquals("should appear", appender.events.get(0).getRenderedMessage());
        } finally {
            LogFactory.LogManager.setThreshold(org.jretty.log.Level.ALL);
        }
    }

    @Test
    public void testLocalLevelOverride() {
        Log4jLogger jlog = new Log4jLogger(Log4jLoggerTest.class.getName() + ".local");
        LoggerWrapper wrapper = new LoggerWrapper(jlog);
        CollectAppender appender = attach(jlog);
        wrapper.setLocalLevel(org.jretty.log.Level.WARN);
        wrapper.info("blocked by local level");
        wrapper.warn("allowed by local level");
        assertEquals(1, appender.events.size());
        assertEquals("allowed by local level", appender.events.get(0).getRenderedMessage());
        assertTrue(wrapper.isInfoEnabled() == false);
    }
}
