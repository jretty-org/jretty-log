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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import org.junit.Test;

/**
 * CompositeLogger 组合路由验证。
 *
 * 修复点回归守护：
 * 1. 有参构造独立可用——修复前静态工厂字段只在无参构造初始化，
 *    new CompositeLogger(name) 后任何日志调用都 NPE；
 * 2. 无参构造 consoleLogger 非null——修复前任何日志调用都 NPE；
 * 3. 2~10参重载委托 log()——修复前自递归SOE；
 * 4. 白名单外的名字不写全量文件、WARN+仍写错误文件；
 * 5. 首次初始化时 appLogPath 等配置键生效（getLogConfig 回退读classpath配置文件），
 *    测试日志写到 target/logs/ 而不是污染源码树。
 */
public class CompositeLoggerTest {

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

    @Test
    public void testNamedInstanceRoutesToErrorFile() throws IOException {
        File errorLog = new File("target/logs/error.log");
        long before = errorLog.exists() ? errorLog.length() : 0L;

        CompositeLogger logger = new CompositeLogger("org.jretty.log.CompositeLoggerTest.named");
        logger.warn("warn-from-named-{}", "instance");
        logger.debug("debug-from-named-instance");

        assertTrue("error file should exist and grow after warn",
                errorLog.exists() && errorLog.length() > before);
        assertTrue(readAll(errorLog).contains("warn-from-named-instance"));
    }

    @Test
    public void testNoArgInstanceNotNPE() throws IOException {
        CompositeLogger logger = new CompositeLogger();
        assertEquals("CompositeLogger", logger.getName());
        // 修复前：consoleLogger为null，任何日志调用都NPE
        logger.info("info-from-noarg");
        logger.warn("warn-from-noarg");
    }

    @Test
    public void testFixedArityDelegationNoRecursion() {
        CompositeLogger logger = new CompositeLogger("org.jretty.log.CompositeLoggerTest.arity");
        // 修复前：debug(msg, new Object[]{p0}) 解析到 debug(Object, Object) 自身 → SOE
        logger.debug("arity {} {}", "a", "b");
        logger.trace("trace-arity {}", "c");
    }

    @Test
    public void testWhitelistBlocksAppFileButNotErrorFile() throws IOException {
        File appLog = new File("target/logs/app.log");
        File errorLog = new File("target/logs/error.log");
        long appBefore = appLog.exists() ? appLog.length() : 0L;
        long errBefore = errorLog.exists() ? errorLog.length() : 0L;

        CompositeLogger logger = new CompositeLogger("com.notwhitelisted.pkg");
        logger.info("whitelist-info-blocked");
        logger.error("whitelist-error-passed");

        String app = (appLog.exists() && appLog.length() > appBefore) ? readAll(appLog) : "";
        assertFalse("app file must not receive non-whitelisted info",
                app.contains("whitelist-info-blocked"));

        assertTrue("error file must receive error regardless of whitelist",
                errorLog.exists() && errorLog.length() > errBefore);
        assertTrue(readAll(errorLog).contains("whitelist-error-passed"));
    }
}
