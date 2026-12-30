package org.slf4j.event;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.LinkedList;
import java.util.Queue;

import org.junit.Test;
import org.slf4j.Marker;
import org.slf4j.helpers.BasicMarkerFactory;
import org.slf4j.helpers.SubstituteLogger;

/**
 * EventRecodingLogger 修复验证（对齐官方1.7.30）：
 * 1. debug(String)记录为DEBUG而非TRACE
 * 2. warn(Marker,...)重载不丢marker
 * 3. 2参/varargs调用提取末尾Throwable
 */
public class EventRecodingLoggerTest {

    private static EventRecodingLogger newLogger(Queue<SubstituteLoggingEvent> queue) {
        SubstituteLogger sub = new SubstituteLogger(
                EventRecodingLoggerTest.class.getName(), queue, false);
        return new EventRecodingLogger(sub, queue);
    }

    @Test
    public void testDebugLevelNotTrace() {
        Queue<SubstituteLoggingEvent> queue = new LinkedList<SubstituteLoggingEvent>();
        EventRecodingLogger rec = newLogger(queue);
        rec.debug("hello");
        // 修复前：recordEvent(Level.TRACE, ...) — debug被记成TRACE
        assertEquals(Level.DEBUG, queue.poll().getLevel());
    }

    @Test
    public void testWarnMarkerPreserved() {
        Queue<SubstituteLoggingEvent> queue = new LinkedList<SubstituteLoggingEvent>();
        EventRecodingLogger rec = newLogger(queue);
        Marker marker = new BasicMarkerFactory().getMarker("WM");

        rec.warn(marker, "msg");
        rec.warn(marker, "format {}", "arg");
        rec.warn(marker, "format {} {}", "a", "b");
        rec.warn(marker, "format {}", "arg", new RuntimeException("boom"));

        assertEquals(4, queue.size());
        while (!queue.isEmpty()) {
            // 修复前：前两个warn(Marker,...)重载丢marker
            assertSame(marker, queue.poll().getMarker());
        }
    }

    @Test
    public void test2ArgsThrowableExtracted() {
        Queue<SubstituteLoggingEvent> queue = new LinkedList<SubstituteLoggingEvent>();
        EventRecodingLogger rec = newLogger(queue);
        RuntimeException boom = new RuntimeException("boom");

        rec.trace("a {} b {}", "x", boom);
        SubstituteLoggingEvent ev = queue.poll();
        // 修复前：throwable留在argArray里且getThrowable()为null
        assertSame(boom, ev.getThrowable());
        assertEquals(1, ev.getArgumentArray().length);
        assertEquals("x", ev.getArgumentArray()[0]);
    }

    @Test
    public void testVarargsThrowableExtracted() {
        Queue<SubstituteLoggingEvent> queue = new LinkedList<SubstituteLoggingEvent>();
        EventRecodingLogger rec = newLogger(queue);
        RuntimeException boom = new RuntimeException("boom");

        rec.error("m {} {}", "a", "b", boom);
        SubstituteLoggingEvent ev = queue.poll();
        assertSame(boom, ev.getThrowable());
        assertEquals(2, ev.getArgumentArray().length);

        rec.error("no throwable", "a", "b");
        ev = queue.poll();
        assertNull(ev.getThrowable());
        assertEquals(2, ev.getArgumentArray().length);
    }

    @Test
    public void testSingleArgThrowableExtracted() {
        Queue<SubstituteLoggingEvent> queue = new LinkedList<SubstituteLoggingEvent>();
        EventRecodingLogger rec = newLogger(queue);
        RuntimeException boom = new RuntimeException("boom");

        // (Object)强转避免重载解析到info(String,Throwable)（RuntimeException更具体匹配Throwable）
        rec.info("only {} arg", (Object) boom);
        SubstituteLoggingEvent ev = queue.poll();
        assertSame(boom, ev.getThrowable());
        assertEquals(0, ev.getArgumentArray().length);
    }
}
