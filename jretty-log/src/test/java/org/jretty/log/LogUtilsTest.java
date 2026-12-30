package org.jretty.log;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Date;

import org.junit.Test;

public class LogUtilsTest {

    @Test
    public void testGetFilenameWithoutExtension() {
        // 常规
        assertEquals("myfile", LogUtils.getFilenameWithoutExtension("mypath/myfile.txt"));
        assertEquals("c", LogUtils.getFilenameWithoutExtension("a/b/c"));
        // 无后缀
        assertEquals("myfile", LogUtils.getFilenameWithoutExtension("mypath/myfile"));
        // Windows分隔符 + 无后缀（修复前返回整条路径）
        assertEquals("app", LogUtils.getFilenameWithoutExtension("C:\\logs\\app"));
        // Windows分隔符 + 带后缀
        assertEquals("app", LogUtils.getFilenameWithoutExtension("C:\\logs\\app.log"));
        // 混合分隔符
        assertEquals("app", LogUtils.getFilenameWithoutExtension("C:/logs\\app"));
        // null
        assertNull(LogUtils.getFilenameWithoutExtension(null));
    }

    @Test
    public void testGetFilenameExtension() {
        assertEquals("txt", LogUtils.getFilenameExtension("mypath/myfile.txt"));
        assertEquals("log", LogUtils.getFilenameExtension("C:\\logs\\app.log"));
        assertNull(LogUtils.getFilenameExtension("a/b/c"));
        assertNull(LogUtils.getFilenameExtension(null));
    }

    @Test
    public void testStripFilenameFromPath() {
        assertEquals("mypath/", LogUtils.stripFilenameFromPath("mypath/myfile.txt"));
        assertEquals("C:/logs/", LogUtils.stripFilenameFromPath("C:\\logs\\app.log"));
        assertEquals("nofolder", LogUtils.stripFilenameFromPath("nofolder"));
        assertNull(LogUtils.stripFilenameFromPath(null));
    }

    @Test
    public void testReplace() {
        assertEquals("val=42", LogUtils.replace("val={}", 42));
        // 占位符多于参数时保留占位符
        assertEquals("a,b,{}", LogUtils.replace("{},{},{}", "a", "b"));
        assertEquals("x", LogUtils.replace("x", 1, 2));
        assertNull(LogUtils.replace(null, 1));
        assertEquals("s", LogUtils.replace("s", (Object[]) null));
        assertEquals("null", LogUtils.replace("{}", (Object) null));
    }

    @Test
    public void testFormat() {
        // 1451063867890ms -> 03:57:47,890 (GMT-8时区按本地时区计算，只验证格式)
        String s = LogUtils.format(new Date(1451063867890L));
        assertEquals(true, s.matches("\\d{2}:\\d{2}:\\d{2},\\d{3}"));
        assertEquals(12, s.length()); // HH:mm:ss,SSS 共12字符
    }

    @Test
    public void testToString() {
        java.util.Map<String, String> m = new java.util.LinkedHashMap<String, String>();
        m.put("a", "1");
        m.put("b", "2");
        assertEquals("a=1\r\nb=2", LogUtils.toString(m));
        assertEquals("", LogUtils.toString(null));
        assertEquals("", LogUtils.toString(new java.util.HashMap<String, String>()));
    }
}
