package org.jretty.log;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import org.junit.Test;

public class LoggerManagerTest {

    private static final String NAME = LoggerManagerTest.class.getName() + ".concurrent";
    private static final int THREADS = 20;
    private static final int LOOPS = 1000;

    @Test
    public void testConcurrentIncrementNoLostUpdate() throws Exception {
        LoggerManager.getLoggerExeMap().remove(NAME); // 清掉可能的旧计数
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREADS);
        for (int i = 0; i < THREADS; i++) {
            Thread t = new Thread(new Runnable() {
                public void run() {
                    try {
                        start.await();
                        for (int j = 0; j < LOOPS; j++) {
                            LoggerManager.infoIncrement(NAME);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    } finally {
                        done.countDown();
                    }
                }
            });
            t.start();
        }
        start.countDown();
        done.await();
        LoggerExeInfo info = LoggerManager.getLoggerExeMap().get(NAME);
        assertEquals(THREADS * LOOPS, info.getInfoCount());
    }

    @Test
    public void testComparatorContract() {
        LoggerExeInfo a = new LoggerExeInfo("a");
        a.setInfoCount(5);
        a.setWarnCount(1);
        LoggerExeInfo b = new LoggerExeInfo("b");
        b.setInfoCount(5);
        b.setWarnCount(1);

        LoggerManager.LoggerExeCountComparator cmp = new LoggerManager.LoggerExeCountComparator();
        // 相等元素必须返回0（修复前返回-1，违反比较器契约）
        assertEquals(0, cmp.compare(a, b));
        assertEquals(0, cmp.compare(a, a));

        // 大量相等元素排序，修复前TimSort可能抛"Comparison method violates its general contract"
        List<LoggerExeInfo> list = new ArrayList<LoggerExeInfo>();
        for (int i = 0; i < 1000; i++) {
            LoggerExeInfo e = new LoggerExeInfo("n" + i);
            e.setInfoCount(i % 3);
            list.add(e);
        }
        Collections.shuffle(list, new java.util.Random(42));
        Collections.sort(list, cmp);
        // 降序：第一个元素计数 >= 最后一个元素计数
        assertEquals(true, list.get(0).getInfoCount() >= list.get(list.size() - 1).getInfoCount());
    }
}
