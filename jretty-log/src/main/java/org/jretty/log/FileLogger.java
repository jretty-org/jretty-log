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
 * Create by ZollTy on 2013-6-20 (http://blog.zollty.com/, zollty@163.com)
 */
package org.jretty.log;

import java.io.Serializable;

/**
 * 基于SimpleFileAppender的具体文件日志实现类
 *
 * @author zollty
 * @since 2025-02-07
 */
public class FileLogger implements Logger, Serializable {

    private static final long serialVersionUID = -8917236541234567890L;

    private String name;
    private final SimpleFileAppender appender;

    public FileLogger(String name, SimpleFileAppender appender) {
        this.name = name;
        this.appender = appender;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isTraceEnabled() {
        return appender.isEffectiveLevel(Level.TRACE);
    }

    @Override
    public boolean isDebugEnabled() {
        return appender.isEffectiveLevel(Level.DEBUG);
    }

    @Override
    public boolean isInfoEnabled() {
        return appender.isEffectiveLevel(Level.INFO);
    }

    @Override
    public boolean isWarnEnabled() {
        return appender.isEffectiveLevel(Level.WARN);
    }

    @Override
    public boolean isErrorEnabled() {
        return appender.isEffectiveLevel(Level.ERROR);
    }

    @Override
    public void trace(Object message) {
        appender.add(message, name, Level.TRACE, null);
    }

    @Override
    public void trace(Throwable e) {
        appender.add(null, name, Level.TRACE, e);
    }

    @Override
    public void trace(Throwable e, Object message) {
        appender.add(message, name, Level.TRACE, e);
    }

    @Override
    public void trace(Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.TRACE, null);
    }

    @Override
    public void trace(Throwable e, Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.TRACE, e);
    }

    @Override
    public void debug(Object message) {
        appender.add(message, name, Level.DEBUG, null);
    }

    @Override
    public void debug(Throwable e) {
        appender.add(null, name, Level.DEBUG, e);
    }

    @Override
    public void debug(Throwable e, Object message) {
        appender.add(message, name, Level.DEBUG, e);
    }

    @Override
    public void debug(Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.DEBUG, null);
    }

    @Override
    public void debug(Throwable e, Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.DEBUG, e);
    }

    @Override
    public void info(Object message) {
        appender.add(message, name, Level.INFO, null);
    }

    @Override
    public void info(Throwable e) {
        appender.add(null, name, Level.INFO, e);
    }

    @Override
    public void info(Throwable e, Object message) {
        appender.add(message, name, Level.INFO, e);
    }

    @Override
    public void info(Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.INFO, null);
    }

    @Override
    public void info(Throwable e, Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.INFO, e);
    }

    @Override
    public void warn(Object message) {
        appender.add(message, name, Level.WARN, null);
    }

    @Override
    public void warn(Throwable e) {
        appender.add(null, name, Level.WARN, e);
    }

    @Override
    public void warn(Throwable e, Object message) {
        appender.add(message, name, Level.WARN, e);
    }

    @Override
    public void warn(Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.WARN, null);
    }

    @Override
    public void warn(Throwable e, Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.WARN, e);
    }

    @Override
    public void error(Object message) {
        appender.add(message, name, Level.ERROR, null);
    }

    @Override
    public void error(Throwable e) {
        appender.add(null, name, Level.ERROR, e);
    }

    @Override
    public void error(Throwable e, Object message) {
        appender.add(message, name, Level.ERROR, e);
    }

    @Override
    public void error(Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.ERROR, null);
    }

    @Override
    public void error(Throwable e, Object message, Object... msgParams) {
        appender.add(LogUtils.replace(String.valueOf(message), msgParams), name, Level.ERROR, e);
    }

    // 扩展方法实现（委托给log方法做格式化，不能直接 trace(msg, new Object[]{...})——
    // 该写法会被重载解析到 trace(Object, Object) 自身，导致无限递归）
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

    @Override
    public void log(String callerFQCN, Level level, Throwable t, Object msg, Object... msgParams) {
        if (msg != null) {
            if (msgParams != null && msgParams.length > 0) {
                appender.add(LogUtils.replace(String.valueOf(msg), msgParams), name, level, t);
            } else {
                appender.add(msg, name, level, t);
            }
        } else {
            appender.add(null, name, level, t);
        }
    }


}
