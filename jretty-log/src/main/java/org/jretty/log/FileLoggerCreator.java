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
 * Create by ZollTy on 2013-6-22 (http://blog.zollty.com/, zollty@163.com)
 */
package org.jretty.log;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * 文件日志支持类
 * @author zollty
 * @since 2026-02-07
 */
public class FileLoggerCreator implements LoggerSupport, Closeable {
    private static final Set<String> logFilePaths = new HashSet<String>();
    // 文件相关配置
    private static String defaultLogFilePath = "./logs/app.log"; // 默认日志文件路径

    private SimpleFileAppender appender;
    private final String resolvedLogFilePath;

    public FileLoggerCreator(String logFilePath) {
        if (logFilePath == null || logFilePath.trim().length() == 0) {
            logFilePath = defaultLogFilePath;
        }
        synchronized (logFilePaths) {
            if (logFilePaths.contains(logFilePath)) {
                throw new IllegalArgumentException("can not new FileLoggerCreator, logFilePath: " + logFilePath + " is already exists.");
            }
            logFilePaths.add(logFilePath);
        }
        this.resolvedLogFilePath = logFilePath;
        appender = new SimpleFileAppender(logFilePath);
    }

    public static Map<String, String> getLogConfig() {
        String config = LogFactory.LogManager.getConfigContent();
        if (config == null) {
            // 首次初始化时configContent尚未存储（CompositeLogger在refreshLogConfig过程中
            // 经createLogCreator被实例化，早于storeConfigContent），此时直接读classpath配置文件，
            // 保证appender.CompositeLogger.*等键在首次初始化时同样生效
            InputStream in = Thread.currentThread().getContextClassLoader()
                    .getResourceAsStream(LogFactory.LogManager.SPECIFY_CONFIG_PATH);
            if (in == null) {
                in = Thread.currentThread().getContextClassLoader()
                        .getResourceAsStream(LogFactory.LogManager.DEFAULT_CONFIG_PATH);
            }
            if (in == null) {
                return new HashMap<String, String>();
            }
            Properties props = new Properties();
            try {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalArgumentException(e.getMessage() + ". Can not load the log config file.");
            } finally {
                LogUtils.closeIO(in);
            }
            return LogUtils.covertProperties2Map(props);
        }
        InputStream in = new ByteArrayInputStream(config.getBytes());
        Properties props = new Properties();
        try {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalArgumentException(e.getMessage() + ". Can not load the config: [\n" + config
                    + "\n], please check If it exists? and Can be reached by Thread.currentThread().getContextClassLoader()?");
        }
        return LogUtils.covertProperties2Map(props);
    }

    @Override
    public Logger newInstance(String name) {
        return new FileLogger(name, appender);
    }

    public SimpleFileAppender getAppender() {
        return appender;
    }

    public static String getLogDefaultFilePath() {
        return defaultLogFilePath;
    }

    public static void setDefaultLogFilePath(String logFilePath) {
        FileLoggerCreator.defaultLogFilePath = logFilePath;
    }

    @Override
    public void close() {
        if (appender != null) {
            appender.close();
            appender = null;
            synchronized (logFilePaths) {
                logFilePaths.remove(resolvedLogFilePath);
            }
        }
    }
}
