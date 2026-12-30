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

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 简单文件日志追加器，支持日志文件轮转和压缩功能
 * 
 * 功能特性：
 * 1. 支持将日志输出到指定文件
 * 2. 支持文件大小限制，默认100MB
 * 3. 超过大小限制时自动切换新文件并压缩旧文件
 * 4. 支持最多999个文件的循环写入
 * 5. 提供全局配置选项
 * 
 * @author zollty
 * @since 2025-02-07
 */
public class SimpleFileAppender implements Serializable {

    private static final long serialVersionUID = -4590068452485045671L;

    // 全局配置
    protected Level globalLevel = Level.DEBUG;
    private String MSG_SPLIT = " --> ";
    public String CAUSED_BY = " --> Caused by: \n|- ";
    private String classNameLayout;
    private boolean showThread;
    private int lineLengthLimit = 32000;
    
    // 文件相关配置
    private final String logFilePath; // = "./logs/app.log"; // 默认日志文件路径
    private long maxFileSize = 100 * 1024 * 1024; // 默认100MB
    private int maxBackupIndex = 999; // 最大备份数量
    private boolean compressBackup = true; // 是否压缩备份文件
    
    private boolean showMeta = true;
    private transient BufferedWriter writer;
    private transient long currentFileSize = 0;
    private transient int currentFileIndex = 0;
    private transient File currentLogFile;

    protected SimpleFileAppender(String logFilePath) {
        this.logFilePath = logFilePath;
    }

    protected boolean isEffectiveLevel(Level level) {
        return level.isGreaterOrEqual(globalLevel);
    }

    /**
     * 初始化日志文件写入器
     */
    protected synchronized void initWriter() {
        if (writer == null) {
            try {
                currentLogFile = new File(logFilePath);
                File parentDir = currentLogFile.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    parentDir.mkdirs();
                }
                System.out.println("Log file: " + currentLogFile.getAbsolutePath());
                
                // 检查当前文件是否存在且超过大小限制
                if (currentLogFile.exists() && currentLogFile.length() >= maxFileSize) {
                    rollOver();
                }
                
                writer = new BufferedWriter(new FileWriter(currentLogFile, true));
                currentFileSize = currentLogFile.length();
            } catch (IOException e) {
                System.err.println("Failed to initialize log file writer: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * 日志轮转处理
     */
    protected synchronized void rollOver() {
        try {
            // 关闭当前写入器
            if (writer != null) {
                writer.close();
                writer = null;
            }

            // 压缩当前文件
            if (compressBackup && currentLogFile.exists() && currentLogFile.length() > 0) {
                compressLogFile(currentLogFile, currentFileIndex);
            }

            if (currentFileIndex >= maxBackupIndex) {
                currentFileIndex = 0; // 重置索引
            }

            currentFileIndex++;
            
            // 重新初始化写入器
            initWriter();
            
        } catch (IOException e) {
            System.err.println("Failed to rollover log file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 压缩日志文件
     */
    private void compressLogFile(File fileToCompress, int index) throws IOException {
        String fileName = fileToCompress.getName();
        String baseName = LogUtils.getFilenameWithoutExtension(fileName);
        String extension = LogUtils.getFilenameExtension(fileName);
        String zipFileName = String.format("%s-%03d.%s.zip", baseName, index, extension);
        
        File zipFile = new File(fileToCompress.getParentFile(), zipFileName);
        // 删除旧文件
        if(zipFile.exists()) {
            zipFile.delete();
        }
        
        try (FileInputStream fis = new FileInputStream(fileToCompress);
             ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            
            ZipEntry zipEntry = new ZipEntry(fileToCompress.getName());
            zos.putNextEntry(zipEntry);
            
            byte[] buffer = new byte[1024];
            int length;
            while ((length = fis.read(buffer)) > 0) {
                zos.write(buffer, 0, length);
            }
            zos.closeEntry();
        }
        
        // 删除原始文件
        fileToCompress.delete();
    }

    /**
     * 写入日志内容
     */
    protected synchronized void add(Object message, String className, Level level, Throwable throwable) {
        if (!isEffectiveLevel(level)) {
            return;
        }

        // 确保写入器已初始化
        initWriter();

        StringBuilder sb = new StringBuilder();
        if (showMeta) {
            sb.append(LogUtils.format(new Date()));
            if (showThread) {
                sb.append(" [");
                sb.append(Thread.currentThread().getName());
                sb.append("]");
            }
            sb.append(" [");
            sb.append(level);
            sb.append("] ");
            if ("simple".equals(classNameLayout)) {
                sb.append(stripToSimpleClassName(className));
            } else {
                sb.append(className);
            }
            if (message != null) {
                sb.append(MSG_SPLIT);
                sb.append(message);
            }
            if (throwable != null) {
                String stack = LogUtils.getStackTraceStr(throwable);
                if (stack != null && !stack.isEmpty()) {
                    sb.append(CAUSED_BY).append(stack);
                }
            }
        } else {
            if (message != null) {
                if (throwable != null) {
                    sb.append(message).append(CAUSED_BY).append(LogUtils.getStackTraceStr(throwable));
                } else {
                    sb.append(message);
                }
            } else if (throwable != null) {
                sb.append(LogUtils.getStackTraceStr(throwable));
            }
        }

        String logContent = sb.toString();
        
        try {
            if (writer != null) {
                // 检查是否需要截断超长行
                if (logContent.length() > lineLengthLimit) {
                    logContent = logContent.substring(0, lineLengthLimit - 32) + "....(len=" + logContent.length() + ")";
                }
                
                writer.write(logContent);
                writer.newLine();
                writer.flush();
                
                currentFileSize += logContent.length() + 1; // +1 for newline
                
                // 检查是否需要轮转
                if (currentFileSize >= maxFileSize) {
                    rollOver();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to write log: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 关闭资源
     */
    public synchronized void close() {
        if (writer != null) {
            try {
                writer.close();
            } catch (IOException e) {
                System.err.println("Failed to close log writer: " + e.getMessage());
            }
            writer = null;
        }
    }

    public void setGlobalLevel(final String level) {
        this.globalLevel = Level.toLevel(level);
    }

    public Level getGlobalLevel() {
        return globalLevel;
    }

    public String getClassNameLayout() {
        return classNameLayout;
    }

    public void setClassNameLayout(String classNameLayout) {
        this.classNameLayout = classNameLayout;
    }

    public void setShowThread(boolean showThread) {
        this.showThread = showThread;
    }

    public void setLineLengthLimit(int lineLengthLimit) {
        this.lineLengthLimit = lineLengthLimit;
    }

    public String getLogFilePath() {
        return logFilePath;
    }

    public long getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(long maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public int getMaxBackupIndex() {
        return maxBackupIndex;
    }

    public void setMaxBackupIndex(int maxBackupIndex) {
        this.maxBackupIndex = maxBackupIndex;
    }

    public boolean isCompressBackup() {
        return compressBackup;
    }

    public void setCompressBackup(boolean compressBackup) {
        this.compressBackup = compressBackup;
    }

    public void setShowMeta(boolean showMeta) {
        this.showMeta = showMeta;
    }

    public boolean isShowMeta() {
        return this.showMeta;
    }

    // 辅助方法
    private static String stripToSimpleClassName(String className) {
        int pos = className.lastIndexOf(".") + 1;
        return className.substring(pos);
    }

    /**
     * 资源清理方法，应在应用结束时手动调用
     */
    public void cleanup() {
        close();
    }
}