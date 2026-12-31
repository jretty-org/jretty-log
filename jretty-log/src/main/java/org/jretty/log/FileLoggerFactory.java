/*
 * Copyright (C) 2013-2025 the original author or authors.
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
 * Create by ZollTy on 2026-6-20 (http://blog.zollty.com/, zollty@163.com)
 */
package org.jretty.log;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 文件日志工厂类，用于创建和管理FileLogger实例
 * 
 * 使用方式：
 * 1. 通过构造器传入日志文件路径完成初始化：new FileLoggerFactory("./logs/app.log")
 * 2. 初始化完成后即可调用其他方法获取Logger实例或进行配置
 * 3. 应用结束时调用 shutdown() 关闭资源（shutdown后不可再getLogger）
 * 
 * @author zollty
 * @since 2026-02-07
 */
public class FileLoggerFactory implements ILoggerFactory {

    private final FakeLogger fakeLogger = new FakeLogger("FakeLogger");
    
    // 日志映射缓存
    private final ConcurrentMap<String, Logger> loggerMap = new ConcurrentHashMap<>();
    private volatile FileLoggerCreator loggerCreator;
    
    // 白名单配置
    private final Set<String> whiteListPrefixes = new HashSet<>();
    private volatile boolean whiteListEnabled = false;

    public FileLoggerFactory(String logFilePath) {
        this(logFilePath, null);
    }

    public FileLoggerFactory(String logFilePath, Map<String, String> config) {
        loggerCreator = new FileLoggerCreator(logFilePath);
        if (config == null) {
            config = FileLoggerCreator.getLogConfig();
        }

        String appLogPrefixes = config.get("appender.FileLogger.loggerPrefixes");
        if (appLogPrefixes != null) {
            whiteListEnabled = true;
            for (String prefix : appLogPrefixes.split(",")) {
                this.whiteListPrefixes.add(prefix.trim());
            }
        }

        String rootLogger = config.get("rootLogger");
        if (rootLogger != null && rootLogger.trim().length() > 0) {
            String[] rootarry = rootLogger.split(",");
            String threshold = rootarry[0].toUpperCase().trim();
            CompositeLogger.globalLevel = Level.toLevel(threshold);
            setGlobalLevel(threshold);
        }
        String errorLogLevel = config.get("appender.FileLogger.logLevel");
        if (errorLogLevel != null) {
            setGlobalLevel(errorLogLevel.trim());
        }
        String showMeta = config.get("appender.FileLogger.showMeta");
        if (showMeta != null) {
            if ("true".equals(showMeta.trim().toLowerCase())) {
                setShowMeta(true);
            } else if ("false".equals(showMeta.trim().toLowerCase())) {
                setShowMeta(false);
            }
        }
    }


    /**
     * 启用白名单模式
     * 
     * @param prefixes 允许的日志名称前缀数组
     */
    public void enableWhiteList(String... prefixes) {
        if (prefixes != null && prefixes.length > 0) {
            whiteListEnabled = true;
            whiteListPrefixes.clear();
            for (String prefix : prefixes) {
                if (prefix != null && !prefix.trim().isEmpty()) {
                    whiteListPrefixes.add(prefix);
                }
            }
        }
    }

    public void setWhiteList(Set<String> prefixes) {
        if (prefixes != null) {
            enableWhiteList(prefixes.toArray(new String[prefixes.size()]));
        }
    }

    /**
     * 禁用白名单模式
     */
    public void disableWhiteList() {
        whiteListEnabled = false;
        whiteListPrefixes.clear();
    }

    /**
     * 检查给定的名称是否在白名单中
     * 
     * @param name 日志名称
     * @return true如果在白名单中或白名单未启用，false否则
     */
    public boolean isInWhiteList(String name) {
        if (!whiteListEnabled || whiteListPrefixes.isEmpty()) {
            return true;
        }
        if (name == null) {
            return false;
        }
        
        for (String prefix : whiteListPrefixes) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取指定名称的文件日志实例
     * 
     * @param name 日志名称
     * @return Logger实例
     */
    @Override
    public Logger getLogger(String name) {
        FileLoggerCreator creator = this.loggerCreator;
        if (creator == null) {
            throw new IllegalStateException("FileLoggerFactory has been shutdown, can not getLogger: " + name);
        }
        Logger logger = this.loggerMap.get(name);
        if (logger == null) {
            if (isInWhiteList(name)) {
                logger = creator.newInstance(name);
            } else {
                logger = fakeLogger;
            }
            Logger oldLogger = this.loggerMap.putIfAbsent(name, logger);
            if (oldLogger != null) {
                logger = oldLogger;
            }
        }
        return logger;
    }

    /**
     * 获取指定类的文件日志实例
     * 
     * @param clazz 类对象
     * @return Logger实例
     */
    public Logger getLogger(Class<?> clazz) {
        return getLogger(clazz.getName());
    }


    /**
     * 清除所有日志实例缓存
     * 
     * @throws IllegalStateException 如果未初始化
     */
    public void clearLoggerCache() {
        this.loggerMap.clear();
    }

    /**
     * 关闭所有日志资源
     */
    public synchronized void shutdown() {
        this.loggerCreator.close();
        this.loggerMap.clear();
        this.loggerCreator = null;
    }

    // 静态配置方法
    public void setGlobalLevel(final String level) {
        this.loggerCreator.getAppender().setGlobalLevel(level);
    }

    public Level getGlobalLevel() {
        return this.loggerCreator.getAppender().getGlobalLevel();
    }

    public String getClassNameLayout() {
        return this.loggerCreator.getAppender().getClassNameLayout();
    }

    public void setClassNameLayout(String classNameLayout) {
        this.loggerCreator.getAppender().setClassNameLayout(classNameLayout);
    }

    public void setShowThread(boolean showThread) {
        this.loggerCreator.getAppender().setShowThread(showThread);
    }

    public void setLineLengthLimit(int lineLengthLimit) {
        this.loggerCreator.getAppender().setLineLengthLimit(lineLengthLimit);
    }

    public String getLogFilePath() {
        return this.loggerCreator.getAppender().getLogFilePath();
    }

    public long getMaxFileSize() {
        return this.loggerCreator.getAppender().getMaxFileSize();
    }

    public void setMaxFileSize(long maxFileSize) {
        this.loggerCreator.getAppender().setMaxFileSize(maxFileSize);
    }

    public int getMaxBackupIndex() {
        return this.loggerCreator.getAppender().getMaxBackupIndex();
    }

    public void setMaxBackupIndex(int maxBackupIndex) {
        this.loggerCreator.getAppender().setMaxBackupIndex(maxBackupIndex);
    }

    public boolean isCompressBackup() {
        return this.loggerCreator.getAppender().isCompressBackup();
    }

    public void setCompressBackup(boolean compressBackup) {
        this.loggerCreator.getAppender().setCompressBackup(compressBackup);
    }

    public void setShowMeta(boolean showMeta) {
        this.loggerCreator.getAppender().setShowMeta(showMeta);
    }

    public boolean isShowMeta() {
        return this.loggerCreator.getAppender().isShowMeta();
    }

}