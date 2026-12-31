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

import java.io.Serializable;
import java.util.*;

/**
 * 组合日志器，将日志转发给多个日志器（控制台 + 全量文件 + 错误文件），并支持日志级别过滤
 * @author zollty
 * @since 2026-02-07
 */
public class CompositeLogger implements Logger, LoggerSupport, Serializable {
    // 全局配置
    protected static Level globalLevel = Level.DEBUG;

    private final String name;

    private final ConsoleLogger consoleLogger;
    private static FileLoggerFactory fileLoggerFactoryApp;
    private static FileLoggerFactory fileLoggerFactoryError;

    public CompositeLogger(String name) {
        initDefaultFactories();
        this.name = name;
        this.consoleLogger = new ConsoleLogger(name);
    }

    public CompositeLogger() {
        this("CompositeLogger");
    }

    /**
     * 初始化全局共用的文件日志工厂（全量文件 + 错误文件两个目的地）。
     * 幂等且线程安全：所有实例共享同一组工厂，避免对同一日志文件重复创建appender
     * （FileLoggerCreator会对同路径的重复创建抛异常）。
     */
    private static synchronized void initDefaultFactories() {
        if (fileLoggerFactoryApp != null) {
            return;
        }
        Map<String, String> config = FileLoggerCreator.getLogConfig();

        fileLoggerFactoryApp = new FileLoggerFactory(
                getConfigValue(config, "appender.CompositeLogger.appLogPath", "./logs/app.log"),
                config
        );
        fileLoggerFactoryError = new FileLoggerFactory(
                getConfigValue(config, "appender.CompositeLogger.errorLogPath", "./logs/error.log"),
                config
        );

        Set<String> prefixes = new HashSet<String>();
        String appLogPrefixes = config.get("appender.CompositeLogger.appLoggerPrefixes");
        if (appLogPrefixes != null) {
            for (String prefix : appLogPrefixes.split(",")) {
                prefixes.add(prefix.trim());
            }
        }
        fileLoggerFactoryApp.setWhiteList(prefixes);

        fileLoggerFactoryError.setGlobalLevel(getConfigValue(config, "appender.CompositeLogger.errorLogLevel", "WARN"));
        fileLoggerFactoryApp.setGlobalLevel(getConfigValue(config, "appender.CompositeLogger.appLogLevel", "DEBUG"));
    }

    private static String getConfigValue(Map<String, String> config, String key, String defVal) {
        String value = config.get(key);
        return (value != null && value.trim().length() > 0) ? value : defVal;
    }


    // ==================== 核心路由逻辑 ====================
    /**
     * 核心路由方法：可以根据已知参数信息（如调用者包名和日志级别）决定使用哪个appender
     */
    protected List<Logger> matchLoggers(Level level, Object message, Throwable throwable) {
        List<Logger> loggers = new ArrayList<Logger>();
        loggers.add(consoleLogger);
        String loggerName = name == null ? "CompositeLogger" : name;
        if (level.isGreaterOrEqual(Level.WARN)) {
            loggers.add(this.fileLoggerFactoryError.getLogger(loggerName));
        }
        if (this.fileLoggerFactoryApp.isInWhiteList(loggerName)) {
            loggers.add(this.fileLoggerFactoryApp.getLogger(loggerName));
        }
        return loggers;
    }

    private void routeLog(Level level, Object message, Throwable throwable) {
        if (!isEffectiveLevel(level)) {
            return;
        }
        List<Logger> loggers = matchLoggers(level, message, throwable);
        for (Logger logger : loggers) {
            logger.log(this.name, level, throwable, message);
        }
    }

    // ==================== Logger接口实现 ====================

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isTraceEnabled() {
        return isEffectiveLevel(Level.TRACE);
    }

    @Override
    public boolean isDebugEnabled() {
        return isEffectiveLevel(Level.DEBUG);
    }


    @Override
    public boolean isInfoEnabled() {
        return isEffectiveLevel(Level.INFO);
    }

    @Override
    public boolean isWarnEnabled() {
        return isEffectiveLevel(Level.WARN);
    }

    @Override
    public boolean isErrorEnabled() {
        return isEffectiveLevel(Level.ERROR);
    }

    protected boolean isEffectiveLevel(Level level) {
        return level.isGreaterOrEqual(globalLevel);
    }


    @Override
    public void trace(Object message) {
        routeLog(Level.TRACE, message, null);
    }

    @Override
    public void trace(Throwable e) {
        routeLog(Level.TRACE, null, e);
    }

    @Override
    public void trace(Throwable e, Object message) {
        routeLog(Level.TRACE, message, e);
    }

    @Override
    public void trace(Object message, Object... msgParams) {
        routeLog(Level.TRACE, LogUtils.replace(String.valueOf(message), msgParams), null);
    }

    @Override
    public void trace(Throwable e, Object message, Object... msgParams) {
        routeLog(Level.TRACE, LogUtils.replace(String.valueOf(message), msgParams), e);
    }

    @Override
    public void debug(Object message) {
        routeLog(Level.DEBUG, message, null);
    }

    @Override
    public void debug(Throwable e) {
        routeLog(Level.DEBUG, null, e);
    }

    @Override
    public void debug(Throwable e, Object message) {
        routeLog(Level.DEBUG, message, e);
    }

    @Override
    public void debug(Object message, Object... msgParams) {
        routeLog(Level.DEBUG, LogUtils.replace(String.valueOf(message), msgParams), null);
    }

    @Override
    public void debug(Throwable e, Object message, Object... msgParams) {
        routeLog(Level.DEBUG, LogUtils.replace(String.valueOf(message), msgParams), e);
    }

    @Override
    public void info(Object message) {
        routeLog(Level.INFO, message, null);
    }

    @Override
    public void info(Throwable e) {
        routeLog(Level.INFO, null, e);
    }

    @Override
    public void info(Throwable e, Object message) {
        routeLog(Level.INFO, message, e);
    }

    @Override
    public void info(Object message, Object... msgParams) {
        routeLog(Level.INFO, LogUtils.replace(String.valueOf(message), msgParams), null);
    }

    @Override
    public void info(Throwable e, Object message, Object... msgParams) {
        routeLog(Level.INFO, LogUtils.replace(String.valueOf(message), msgParams), e);
    }

    @Override
    public void warn(Object message) {
        routeLog(Level.WARN, message, null);
    }

    @Override
    public void warn(Throwable e) {
        routeLog(Level.WARN, null, e);
    }

    @Override
    public void warn(Throwable e, Object message) {
        routeLog(Level.WARN, message, e);
    }

    @Override
    public void warn(Object message, Object... msgParams) {
        routeLog(Level.WARN, LogUtils.replace(String.valueOf(message), msgParams), null);
    }

    @Override
    public void warn(Throwable e, Object message, Object... msgParams) {
        routeLog(Level.WARN, LogUtils.replace(String.valueOf(message), msgParams), e);
    }

    @Override
    public void error(Object message) {
        routeLog(Level.ERROR, message, null);
    }

    @Override
    public void error(Throwable e) {
        routeLog(Level.ERROR, null, e);
    }

    @Override
    public void error(Throwable e, Object message) {
        routeLog(Level.ERROR, message, e);
    }

    @Override
    public void error(Object message, Object... msgParams) {
        routeLog(Level.ERROR, LogUtils.replace(String.valueOf(message), msgParams), null);
    }

    @Override
    public void error(Throwable e, Object message, Object... msgParams) {
        routeLog(Level.ERROR, LogUtils.replace(String.valueOf(message), msgParams), e);
    }

    @Override
    public void log(String callerFQCN, Level level, Throwable t, Object msg, Object... msgParams) {
        if (msg != null) {
            if (msgParams != null && msgParams.length > 0) {
                routeLog(level, LogUtils.replace(String.valueOf(msg), msgParams), t);
            } else {
                routeLog(level, msg, t);
            }
        } else {
            routeLog(level, null, t);
        }
    }

    @Override
    public Logger newInstance(String name) {
        return new CompositeLogger(name);
    }

    // ==================== 扩展方法实现 ====================
    // 统一委托给log方法做格式化，不能直接 trace(msg, new Object[]{...})——
    // 该写法会被重载解析到 trace(Object, Object) 自身，导致无限递归

    @Override
    public void trace(Object message, Object p0) {
        log(name, Level.TRACE, null, message, p0);
    }

    @Override
    public void trace(Object message, Object p0, Object p1) {
        log(name, Level.TRACE, null, message, p0, p1);
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2) {
        log(name, Level.TRACE, null, message, p0, p1, p2);
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3) {
        log(name, Level.TRACE, null, message, p0, p1, p2, p3);
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        log(name, Level.TRACE, null, message, p0, p1, p2, p3, p4);
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        log(name, Level.TRACE, null, message, p0, p1, p2, p3, p4, p5);
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        log(name, Level.TRACE, null, message, p0, p1, p2, p3, p4, p5, p6);
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        log(name, Level.TRACE, null, message, p0, p1, p2, p3, p4, p5, p6, p7);
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        log(name, Level.TRACE, null, message, p0, p1, p2, p3, p4, p5, p6, p7, p8);
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        log(name, Level.TRACE, null, message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
    }

    @Override
    public void debug(Object message, Object p0) {
        log(name, Level.DEBUG, null, message, p0);
    }

    @Override
    public void debug(Object message, Object p0, Object p1) {
        log(name, Level.DEBUG, null, message, p0, p1);
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2) {
        log(name, Level.DEBUG, null, message, p0, p1, p2);
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3) {
        log(name, Level.DEBUG, null, message, p0, p1, p2, p3);
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        log(name, Level.DEBUG, null, message, p0, p1, p2, p3, p4);
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        log(name, Level.DEBUG, null, message, p0, p1, p2, p3, p4, p5);
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        log(name, Level.DEBUG, null, message, p0, p1, p2, p3, p4, p5, p6);
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        log(name, Level.DEBUG, null, message, p0, p1, p2, p3, p4, p5, p6, p7);
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        log(name, Level.DEBUG, null, message, p0, p1, p2, p3, p4, p5, p6, p7, p8);
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        log(name, Level.DEBUG, null, message, p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
    }

    public static void setGlobalLevel(final String level) {
        globalLevel = Level.toLevel(level);
    }

    public static Level getGlobalLevel() {
        return globalLevel;
    }

}
