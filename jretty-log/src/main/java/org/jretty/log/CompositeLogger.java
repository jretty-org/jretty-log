package org.jretty.log;

import java.io.Serializable;
import java.util.*;

/**
 * 组合日志器，将日志转发给多个日志器，并支持日志级别过滤
 * @author zollty
 * @since 2026-02-07
 */
public class CompositeLogger implements Logger, LoggerSupport, Serializable {
    // 全局配置
    protected static Level globalLevel = Level.DEBUG;
    // 白名单配置
    private final Set<String> whiteListPrefixes = new HashSet<>();

    private final String name;

    private final ConsoleLogger consoleLogger;
    private static FileLoggerFactory fileLoggerFactoryApp;
    private static FileLoggerFactory fileLoggerFactoryError;

    public CompositeLogger(String name) {
        this.name = name;
        this.consoleLogger = new ConsoleLogger(name);
    }

    public CompositeLogger() {
        this.name = null;
        this.consoleLogger = null;

        Map<String, String> config = FileLoggerCreator.getLogConfig();

        CompositeLogger.fileLoggerFactoryApp = new FileLoggerFactory(
                config.getOrDefault("appender.CompositeLogger.appLogPath", "./logs/app.log"),
                config
        );
        CompositeLogger.fileLoggerFactoryError = new FileLoggerFactory(
                config.getOrDefault("appender.CompositeLogger.errorLogPath", "./logs/error.log"),
                config
        );

        String appLogPrefixes = config.get("appender.CompositeLogger.appLoggerPrefixes");
        if (appLogPrefixes != null) {
            for (String prefix : appLogPrefixes.split(",")) {
                this.whiteListPrefixes.add(prefix.trim());
            }
        }
        CompositeLogger.fileLoggerFactoryApp.setWhiteList(whiteListPrefixes);

        String errorLogLevel = config.getOrDefault("appender.CompositeLogger.errorLogLevel", "WARN");
        CompositeLogger.fileLoggerFactoryError.setGlobalLevel(errorLogLevel.trim());
        String appLogLevel = config.getOrDefault("appender.CompositeLogger.appLogLevel", "DEBUG");
        CompositeLogger.fileLoggerFactoryApp.setGlobalLevel(appLogLevel.trim());

    }


    // ==================== 核心路由逻辑 ====================
    /**
     * 核心路由方法：可以根据已知参数信息（如调用者包名和日志级别）决定使用哪个appender
     */
    protected List<Logger> matchLoggers(Level level, Object message, Throwable throwable) {
        List<Logger> loggers = new ArrayList<>();
        loggers.add(consoleLogger);
        if (level.isGreaterOrEqual(Level.WARN)) {
            loggers.add(this.fileLoggerFactoryError.getLogger(this.name));
        }
        if (this.fileLoggerFactoryApp.isInWhiteList(this.name)) {
            loggers.add(this.fileLoggerFactoryApp.getLogger(this.name));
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

    public void trace(Object message, Object p0) {
        trace(message, new Object[]{p0});
    }

    @Override
    public void trace(Object message, Object p0, Object p1) {
        trace(message, new Object[]{p0, p1});
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2) {
        trace(message, new Object[]{p0, p1, p2});
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3) {
        trace(message, new Object[]{p0, p1, p2, p3});
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        trace(message, new Object[]{p0, p1, p2, p3, p4});
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        trace(message, new Object[]{p0, p1, p2, p3, p4, p5});
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        trace(message, new Object[]{p0, p1, p2, p3, p4, p5, p6});
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        trace(message, new Object[]{p0, p1, p2, p3, p4, p5, p6, p7});
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        trace(message, new Object[]{p0, p1, p2, p3, p4, p5, p6, p7, p8});
    }

    @Override
    public void trace(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        trace(message, new Object[]{p0, p1, p2, p3, p4, p5, p6, p7, p8, p9});
    }

    @Override
    public void debug(Object message, Object p0) {
        debug(message, new Object[]{p0});
    }

    @Override
    public void debug(Object message, Object p0, Object p1) {
        debug(message, new Object[]{p0, p1});
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2) {
        debug(message, new Object[]{p0, p1, p2});
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3) {
        debug(message, new Object[]{p0, p1, p2, p3});
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        debug(message, new Object[]{p0, p1, p2, p3, p4});
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        debug(message, new Object[]{p0, p1, p2, p3, p4, p5});
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        debug(message, new Object[]{p0, p1, p2, p3, p4, p5, p6});
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        debug(message, new Object[]{p0, p1, p2, p3, p4, p5, p6, p7});
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        debug(message, new Object[]{p0, p1, p2, p3, p4, p5, p6, p7, p8});
    }

    @Override
    public void debug(Object message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        debug(message, new Object[]{p0, p1, p2, p3, p4, p5, p6, p7, p8, p9});
    }

    public static void setGlobalLevel(final String level) {
        globalLevel = Level.toLevel(level);
    }

    public static Level getGlobalLevel() {
        return globalLevel;
    }

}
