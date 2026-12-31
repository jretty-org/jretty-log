/*
 * Copyright (C) 2013-2026 the original author or authors.
 *
 * [Jretty-Log && Mlf4j (Monitoring Logging Facade for Java)]
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 */
package org.jretty.log;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import org.junit.Test;

/**
 * FileLogger / SimpleFileAppender 核心行为验证。
 *
 * 修复点回归守护：
 * 1. 2~10参固定参数重载委托 log() 格式化——修复前 trace(msg, new Object[]{p0})
 *    被重载解析到 trace(Object, Object) 自身，无限递归 StackOverflowError；
 * 2. compressBackup=false 时 rollOver 重命名轮转——修复前 rollOver 调 initWriter
 *    重新检查文件大小，文件持续超限导致互相递归 StackOverflowError；
 * 3. FileLoggerCreator 对同路径重复创建抛异常（修复前只查不存，去重永不生效），
 *    close 后释放路径允许重建；
 * 4. shutdown 后 getLogger 快速失败（修复前 NPE）。
 */
public class FileLoggerTest {

    private static String readAll(File f) throws IOException {
        FileInputStream in = new FileInputStream(f);
        try {
            byte[] buf = new byte[(int) f.length()];
            in.read(buf);
            return new String(buf, "UTF-8");
        } finally {
            in.close();
        }
    }

    private File logFile(String name) {
        File f = new File("target/logs/" + name);
        f.delete();
        return f;
    }

    private void cleanRolloverArtifacts(String prefix) {
        File dir = new File("target/logs");
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().startsWith(prefix)) {
                    file.delete();
                }
            }
        }
    }

    @Test
    public void testFixedArityParamsNoRecursion() throws IOException {
        File f = logFile("filetest-arity.log");
        SimpleFileAppender appender = new SimpleFileAppender(f.getPath());
        appender.setGlobalLevel("TRACE"); // 默认DEBUG，不放开则trace被过滤
        FileLogger logger = new FileLogger("FileLoggerTest.arity", appender);

        // 2~10参重载修复前会无限递归，能执行完即说明修复生效
        logger.trace("t1 {}", "a");
        logger.trace("t2 {} {}", "a", "b");
        logger.debug("d1 {}", "x");
        logger.debug("d2 {} {} {}", 1, 2, 3);
        logger.debug("d10 {} {} {} {} {} {} {} {} {} {}", 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        logger.info("i0");
        logger.error(new RuntimeException("boom"), "err {} {}", "p1", "p2");

        appender.close();

        String content = readAll(f);
        assertTrue(content.contains("[TRACE]"));
        assertTrue(content.contains("[INFO]"));
        assertTrue(content.contains("[ERROR]"));
        assertTrue(content.contains("t1 a"));
        assertTrue(content.contains("t2 a b"));
        assertTrue(content.contains("d1 x"));
        assertTrue(content.contains("d2 1 2 3"));
        assertTrue(content.contains("d10 1 2 3 4 5 6 7 8 9 10"));
        assertTrue(content.contains("err p1 p2"));
        assertTrue(content.contains("Caused by"));
        assertTrue(content.contains("java.lang.RuntimeException: boom"));
    }

    @Test
    public void testLevelFilter() throws IOException {
        File f = logFile("filetest-level.log");
        SimpleFileAppender appender = new SimpleFileAppender(f.getPath());
        appender.setGlobalLevel("WARN");
        FileLogger logger = new FileLogger("FileLoggerTest.level", appender);
        logger.info("hidden-info");
        logger.warn("shown-warn");
        appender.close();

        String content = readAll(f);
        assertFalse(content.contains("hidden-info"));
        assertTrue(content.contains("shown-warn"));
    }

    @Test
    public void testRolloverWithCompression() throws IOException {
        cleanRolloverArtifacts("filetest-roll");
        File f = logFile("filetest-roll.log");
        File zip = new File("target/logs/filetest-roll-000.log.zip");

        SimpleFileAppender appender = new SimpleFileAppender(f.getPath());
        appender.setMaxFileSize(512);
        appender.setCompressBackup(true);
        FileLogger logger = new FileLogger("FileLoggerTest.roll", appender);
        for (int i = 0; i < 20; i++) {
            logger.info("rollover compress test message number " + i + " with some padding padding padding padding");
        }
        appender.close();

        assertTrue("zip backup should exist after rollover", zip.exists());
    }

    @Test
    public void testRolloverWithoutCompression() throws IOException {
        cleanRolloverArtifacts("filetest-noroll");
        File f = logFile("filetest-noroll.log");
        File rolled = new File("target/logs/filetest-noroll-000.log");

        SimpleFileAppender appender = new SimpleFileAppender(f.getPath());
        appender.setMaxFileSize(512);
        appender.setCompressBackup(false);
        FileLogger logger = new FileLogger("FileLoggerTest.noroll", appender);
        // 修复前：compressBackup=false 时 rollOver 与 initWriter 互相递归，此处直接SOE
        for (int i = 0; i < 20; i++) {
            logger.info("rollover without compression test message number " + i + " padding padding padding");
        }
        appender.close();

        assertTrue("rolled file should be renamed away when compressBackup=false", rolled.exists());

        // 最后一条消息可能恰好触发轮转落进rolled文件，断言消息总量完整地分布在所有轮转产物中
        StringBuilder all = new StringBuilder();
        File dir = f.getParentFile();
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().startsWith("filetest-noroll")) {
                    all.append(readAll(file));
                }
            }
        }
        String content = all.toString();
        assertTrue(content.contains("message number 0"));
        assertTrue(content.contains("message number 19"));
    }

    @Test
    public void testDuplicatePathRejectedAndReleasedOnClose() throws IOException {
        File f = logFile("filetest-dup.log");
        FileLoggerCreator c1 = new FileLoggerCreator(f.getPath());
        try {
            new FileLoggerCreator(f.getPath());
            fail("duplicate path must be rejected");
        } catch (IllegalArgumentException expected) {
        }
        c1.close();
        // close后路径应被释放，允许重新创建
        FileLoggerCreator c2 = new FileLoggerCreator(f.getPath());
        c2.close();
    }

    @Test
    public void testGetLoggerAfterShutdown() throws IOException {
        File f = logFile("filetest-shutdown.log");
        FileLoggerFactory factory = new FileLoggerFactory(f.getPath());
        factory.getLogger("a").info("hello");
        factory.shutdown();
        try {
            factory.getLogger("b");
            fail("getLogger after shutdown must fail fast");
        } catch (IllegalStateException expected) {
        }
    }
}
