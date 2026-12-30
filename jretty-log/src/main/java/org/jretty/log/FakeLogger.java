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
 * Create by ZollTy on 2026-2-7 (http://blog.zollty.com/, zollty@163.com)
 */
package org.jretty.log;

/**
 * 虚假日志记录器，用于忽略不符合条件的日志请求
 * 所有日志方法都是空实现，不会产生任何实际的日志输出
 *
 * @author zollty
 * @since 2026-02-07
 */
public class FakeLogger implements Logger {

    private final String name;

    public FakeLogger(String name) {
        this.name = name;
    }

    @Override
    public boolean isTraceEnabled() {
        return false;
    }

    @Override
    public boolean isDebugEnabled() {
        return false;
    }

    @Override
    public boolean isInfoEnabled() {
        return false;
    }

    @Override
    public boolean isWarnEnabled() {
        return false;
    }

    @Override
    public boolean isErrorEnabled() {
        return false;
    }

    @Override
    public void log(String callerFQCN, Level level, Throwable t, Object msg, Object... msgParams) {
        // 忽略所有日志请求
    }

    @Override
    public String getName() {
        return name;
    }

    // BasicLog接口的所有方法实现

    @Override
    public void trace(Object message) {
        // 忽略
    }

    @Override
    public void trace(Throwable e) {
        // 忽略
    }

    @Override
    public void trace(Throwable e, Object message) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void trace(Throwable e, Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void debug(Object message) {
        // 忽略
    }

    @Override
    public void debug(Throwable e) {
        // 忽略
    }

    @Override
    public void debug(Throwable e, Object message) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void debug(Throwable e, Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void info(Object message) {
        // 忽略
    }

    @Override
    public void info(Throwable e) {
        // 忽略
    }

    @Override
    public void info(Throwable e, Object message) {
        // 忽略
    }

    @Override
    public void info(Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void info(Throwable e, Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void warn(Object message) {
        // 忽略
    }

    @Override
    public void warn(Throwable e) {
        // 忽略
    }

    @Override
    public void warn(Throwable e, Object message) {
        // 忽略
    }

    @Override
    public void warn(Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void warn(Throwable e, Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void error(Object message) {
        // 忽略
    }

    @Override
    public void error(Throwable e) {
        // 忽略
    }

    @Override
    public void error(Throwable e, Object message) {
        // 忽略
    }

    @Override
    public void error(Object message, Object... msgParams) {
        // 忽略
    }

    @Override
    public void error(Throwable e, Object message, Object... msgParams) {
        // 忽略
    }

    // 扩展方法实现

    @Override
    public void trace(Object message, Object p0) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        // 忽略
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        // 忽略
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        // 忽略
    }
}
