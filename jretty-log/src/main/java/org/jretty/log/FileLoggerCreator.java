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
    private static final Set<String> logFilePaths = new HashSet<>();
    // 文件相关配置
    private static String defaultLogFilePath = "./logs/app.log"; // 默认日志文件路径

    private SimpleFileAppender appender;

    public FileLoggerCreator(String logFilePath) {
        if (logFilePath == null || logFilePath.trim().length() == 0) {
            logFilePath = defaultLogFilePath;
        }
        if (logFilePaths.contains(logFilePath)) {
            throw new IllegalArgumentException("can not new FileLoggerCreator, logFilePath: " + logFilePath + " is already exists.");
        }
        appender = new SimpleFileAppender(logFilePath);
    }

    public static Map<String, String> getLogConfig() {
        String config = LogFactory.LogManager.getConfigContent();
        if (config == null) {
            return new HashMap<>();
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
        appender.close();
        appender = null;
    }
}
