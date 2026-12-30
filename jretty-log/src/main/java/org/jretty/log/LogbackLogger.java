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
 * Create by ZollTy on 2013-6-22 (http://blog.zollty.com/, zollty@163.com)
 */
package org.jretty.log;

import java.io.Serializable;

import org.slf4j.LoggerFactory;
import org.slf4j.spi.LocationAwareLogger;

/**
 * @author zollty
 * @since 2013-6-22
 */
public class LogbackLogger implements org.jretty.log.Logger, LoggerSupport, Serializable {

    private static final long serialVersionUID = -226607492227272649L;
    
    public static final String LOG_NAME = "LOGBACK";
    
    private static final String FQCN = LoggerWrapper.class.getName();

    /** Logger name */
    private final String name;

    static {
        org.slf4j.LoggerFactory.getLogger(LogbackLogger.class);
    }

    /**
     * Return the native Logger instance we are using.
     */
    public org.slf4j.Logger getLogger() {
        return LoggerFactory.getILoggerFactory().getLogger(name);
    }

    public LogbackLogger() {
        this.name = null;
    }

    public LogbackLogger(String name) {
        // 构造器内不能经slf4j工厂解析logger：当类路径上是jretty-slf4j（复刻的org.slf4j）
        // 而非官方slf4j-api+logback绑定组合时，LogbackLogger.getLogger → JrettySlf4jLogFactory
        // → LogFactory.getLogger → new LogbackLogger 会无限递归直到栈溢出。
        // 所有日志方法本来就每次即时调用getLogger()，这里不做预初始化。
        this.name = name;
    }

    @Override
    public org.jretty.log.Logger newInstance(String name) {
        return new LogbackLogger(name);
    }

    @Override
    public void info(Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.INFO_INT, String.valueOf(message), null, null);
    }

    @Override
    public void info(Throwable e) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.INFO_INT, null, null, e);
    }

    @Override
    public void info(Throwable e, Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.INFO_INT, String.valueOf(message), null, e);
    }

    @Override
    public void info(Object message, Object... msgParams) {
        if (getLogger().isInfoEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.INFO_INT, String.valueOf(message), msgParams, null);
        }
    }

    @Override
    public void info(Throwable e, Object message, Object... msgParams) {
        if (getLogger().isInfoEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.INFO_INT, String.valueOf(message), msgParams, e);
        }
    }

    @Override
    public void warn(Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.WARN_INT, String.valueOf(message), null, null);
    }

    @Override
    public void warn(Throwable e) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.WARN_INT, null, null, e);
    }

    @Override
    public void warn(Throwable e, Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.WARN_INT, String.valueOf(message), null, e);
    }

    @Override
    public void warn(Object message, Object... msgParams) {
        if (getLogger().isWarnEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.WARN_INT, String.valueOf(message), msgParams, null);
        }
    }

    @Override
    public void warn(Throwable e, Object message, Object... msgParams) {
        if (getLogger().isWarnEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.WARN_INT, String.valueOf(message), msgParams, e);
        }
    }

    @Override
    public void error(Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.ERROR_INT, String.valueOf(message), null, null);
    }

    @Override
    public void error(Throwable e) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.ERROR_INT, null, null, e);
    }

    @Override
    public void error(Throwable e, Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.ERROR_INT, String.valueOf(message), null, e);
    }

    @Override
    public void error(Object message, Object... msgParams) {
        if (getLogger().isErrorEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.ERROR_INT, String.valueOf(message), msgParams, null);
        }
    }

    @Override
    public void error(Throwable e, Object message, Object... msgParams) {
        if (getLogger().isErrorEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.ERROR_INT, String.valueOf(message), msgParams, e);
        }
    }

    @Override
    public void debug(Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, String.valueOf(message), null, null);
    }

    @Override
    public void debug(Throwable e) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, null, null, e);
    }

    @Override
    public void debug(Throwable e, Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, String.valueOf(message), null, e);
    }

    @Override
    public void debug(Object message, Object... msgParams) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, String.valueOf(message), msgParams, null);
        }
    }

    @Override
    public void debug(Throwable e, Object message, Object... msgParams) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, String.valueOf(message), msgParams, e);
        }
    }

    @Override
    public void trace(Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, String.valueOf(message), null, null);
    }

    @Override
    public void trace(Throwable e) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, null, null, e);
    }

    @Override
    public void trace(Throwable e, Object message) {
        ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, String.valueOf(message), null, e);
    }

    @Override
    public void trace(Object message, Object... msgParams) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, String.valueOf(message), msgParams, null);
        }
    }

    @Override
    public void trace(Throwable e, Object message, Object... msgParams) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, String.valueOf(message), msgParams, e);
        }
    }

    @Override
    public void log(String callerFQCN, org.jretty.log.Level lev, Throwable t, Object msg, Object... msgParams) {
        int level;
        if (org.jretty.log.Level.TRACE.isGreaterOrEqual(lev)) {
            level = LocationAwareLogger.TRACE_INT;
        }
        else if (org.jretty.log.Level.DEBUG.isGreaterOrEqual(lev)) {
            level = LocationAwareLogger.DEBUG_INT;
        }
        else if (org.jretty.log.Level.INFO.isGreaterOrEqual(lev)) {
            level = LocationAwareLogger.INFO_INT;
        }
        else if (org.jretty.log.Level.WARN.isGreaterOrEqual(lev)) {
            level = LocationAwareLogger.WARN_INT;
        }
        else if (org.jretty.log.Level.ERROR.isGreaterOrEqual(lev)) {
            level = LocationAwareLogger.ERROR_INT;
        }
        else if (org.jretty.log.Level.FATAL.isGreaterOrEqual(lev)) {
            level = LocationAwareLogger.ERROR_INT;
        }
        else {
            throw new IllegalStateException("Level " + lev + " is not recognized.");
        }
        // 使用调用方传入的FQCN定位用户代码帧；未传入时回退为默认FQCN
        ((LocationAwareLogger)getLogger()).log(null, callerFQCN != null ? callerFQCN : FQCN, level, String.valueOf(msg), msgParams, t);
    }

    @Override
    public boolean isTraceEnabled() {
        return getLogger().isTraceEnabled();
    }

    @Override
    public boolean isDebugEnabled() {
        return getLogger().isDebugEnabled();
    }

    @Override
    public boolean isInfoEnabled() {
        return getLogger().isInfoEnabled();
    }

    public boolean isWarnEnabled() {
        return getLogger().isWarnEnabled();
    }

    public boolean isErrorEnabled() {
        return getLogger().isErrorEnabled();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void trace(Object message, Object p0) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0}, null);
        }
    }

    @Override
    public void trace(Object message, Object p0, Object p1) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1}, null);
        }
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2}, null);
        }
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3}, null);
        }
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4}, null);
        }
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5}, null);
        }
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5, p6}, null);
        }
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
            Object p7) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5, p6, p7}, null);
        }
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
            Object p7, Object p8) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
        }
    }
    
    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
            Object p7, Object p8, Object p9) {
        if (getLogger().isTraceEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.TRACE_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0, Object p1) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5, p6}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
            Object p7) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5, p6, p7}, null);
        }
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
            Object p7, Object p8) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
        }
    }
    
    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6,
            Object p7, Object p8, Object p9) {
        if (getLogger().isDebugEnabled()) {
            ((LocationAwareLogger)getLogger()).log(null, FQCN, LocationAwareLogger.DEBUG_INT, 
                    String.valueOf(message), new Object[]{p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
        }
    }

}