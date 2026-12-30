package org.jretty.log;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import org.junit.Test;

/**
 * Jdk14Logger的null消息保护测试
 */
public class Jdk14LoggerTest {

    private static class CollectHandler extends Handler {
        final List<LogRecord> records = new ArrayList<LogRecord>();

        public void publish(LogRecord record) {
            records.add(record);
        }

        public void flush() {
        }

        public void close() {
        }
    }

    @Test
    public void testNullMessageNoNPE() {
        Jdk14Logger jlog = new Jdk14Logger(Jdk14LoggerTest.class.getName() + ".nullmsg");
        CollectHandler handler = new CollectHandler();
        jlog.log.addHandler(handler);
        jlog.log.setUseParentHandlers(false);

        // 修复前：message.toString()直接NPE
        jlog.info(ex(), (Object) null);
        jlog.warn(ex(), (Object) null, "p");
        jlog.log("x.y.Z", org.jretty.log.Level.WARN, null, null, "p");

        assertEquals(3, handler.records.size());
        assertNotNull(handler.records.get(0).getThrown());
    }

    @Test
    public void testVarargsFormat() {
        Jdk14Logger jlog = new Jdk14Logger(Jdk14LoggerTest.class.getName() + ".format");
        CollectHandler handler = new CollectHandler();
        jlog.log.addHandler(handler);
        jlog.log.setUseParentHandlers(false);

        jlog.info("val={},name={}", 42, "test");
        assertEquals(1, handler.records.size());
        assertEquals("val=42,name=test", handler.records.get(0).getMessage());
    }

    @Test
    public void testLevelMapping() {
        Jdk14Logger jlog = new Jdk14Logger(Jdk14LoggerTest.class.getName() + ".level");
        CollectHandler handler = new CollectHandler();
        jlog.log.addHandler(handler);
        jlog.log.setUseParentHandlers(false);
        jlog.log.setLevel(Level.ALL);

        jlog.trace("t");
        jlog.debug("d");
        jlog.info("i");
        jlog.warn("w");
        jlog.error("e");

        assertEquals(5, handler.records.size());
        assertEquals(Level.FINEST, handler.records.get(0).getLevel());
        assertEquals(Level.FINE, handler.records.get(1).getLevel());
        assertEquals(Level.INFO, handler.records.get(2).getLevel());
        assertEquals(Level.WARNING, handler.records.get(3).getLevel());
        assertEquals(Level.SEVERE, handler.records.get(4).getLevel());
    }

    private static Exception ex() {
        return new IllegalStateException("boom");
    }
}
