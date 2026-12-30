package org.jretty.log;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.Test;

public class ConsoleAppenderTest {

    @Test
    public void testTruncationWithTinyLimitNoCrash() {
        PrintStream oldErr = System.err;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setErr(new PrintStream(buf, true));
            ConsoleAppender.setLineLengthLimit(10); // 修复前：lineLengthLimit-32 为负，StringIndexOutOfBounds
            ConsoleLogger log = new ConsoleLogger("truncate.test");
            log.error("this message is definitely longer than 10 chars");
        } finally {
            ConsoleAppender.setLineLengthLimit(32000);
            System.setErr(oldErr);
        }
        String out = buf.toString();
        // 极小limit下cut=0，整行被替换为长度标记（不崩溃、不输出原始超长内容）
        assertTrue(out.contains("....(len="));
        assertTrue(!out.contains("this message is definitely longer"));
    }

    @Test
    public void testNormalMessageNotTruncated() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true));
            ConsoleLogger log = new ConsoleLogger("normal.test");
            log.info("hello {}", "world");
        } finally {
            System.setOut(oldOut);
        }
        String out = buf.toString();
        assertTrue(out.contains("hello world"));
        assertTrue(out.contains("[INFO]"));
        assertTrue(out.contains("normal.test"));
    }

    @Test
    public void testSimpleLayoutWithNullClassNameNoNPE() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true));
            ConsoleAppender.setClassNameLayout("simple");
            // 无参构造className为null，修复前stripToSimpleClassName直接NPE
            ConsoleLogger log = new ConsoleLogger();
            log.setShowMeta(true);
            log.info("simple layout test");
        } finally {
            ConsoleAppender.setClassNameLayout(null);
            System.setOut(oldOut);
        }
        assertTrue(buf.toString().contains("simple layout test"));
    }

    @Test
    public void testErrorGoesToStderrInfoToStdout() {
        PrintStream oldOut = System.out, oldErr = System.err;
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(outBuf, true));
            System.setErr(new PrintStream(errBuf, true));
            ConsoleLogger log = new ConsoleLogger("stream.test");
            log.info("to stdout");
            log.error("to stderr");
        } finally {
            System.setOut(oldOut);
            System.setErr(oldErr);
        }
        assertTrue(errBuf.size() > 0 && errBuf.toString().contains("to stderr"));
        assertTrue(outBuf.size() > 0 && outBuf.toString().contains("to stdout"));
    }

    @Test
    public void testGlobalLevelGate() {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true));
            ConsoleAppender.setGlobalLevel("ERROR");
            ConsoleLogger log = new ConsoleLogger("gate.test");
            log.debug("blocked");
            log.warn("blocked");
            log.info("blocked");
        } finally {
            ConsoleAppender.setGlobalLevel("DEBUG");
            System.setOut(oldOut);
        }
        assertEquals("", buf.toString().trim());
    }
}
