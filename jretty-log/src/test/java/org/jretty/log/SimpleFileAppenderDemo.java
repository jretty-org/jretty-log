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

/**
 * SimpleFileAppender usage example and test class
 * 
 * @author zollty
 * @since 2025-02-07
 */
public class SimpleFileAppenderDemo {

    static FileLoggerFactory factory = new FileLoggerFactory("./logs/test-app.log");

    public static void main(String[] args) {
        // Configure file logging parameters
        configureFileLogging();

        // Get logger instance
        Logger logger = factory.getLogger(SimpleFileAppenderDemo.class);
        
        // Test various log levels
        demonstrateLogging(logger);
        
        // Test log rotation functionality
        testLogRotation(logger);
        
        // Close log resources
        factory.shutdown();
    }

    /**
     * Configure file logging parameters
     */
    private static void configureFileLogging() {
        // Set log file path

        // Set file size limit to 1MB (for testing purposes)
        factory.setMaxFileSize(1024 * 1024); // 1MB
        
        // Set maximum backup count
        factory.setMaxBackupIndex(5);
        
        // Enable compression backup
        factory.setCompressBackup(true);
        
        // Set global log level
        factory.setGlobalLevel("DEBUG");
        
        // Other configurations
        factory.setShowThread(true);
        factory.setClassNameLayout("simple");
        factory.setLineLengthLimit(1000);
    }

    /**
     * Demonstrate various log levels usage
     */
    private static void demonstrateLogging(Logger logger) {
        System.out.println("=== Starting basic logging demonstration ===");
        
        // TRACE level logging
        logger.trace("This is a TRACE level log message");
        logger.trace("TRACE log with parameters: {}, {}", "param1", "param2");
        logger.trace(new Exception("Simulated exception"), "TRACE log with exception");
        
        // DEBUG level logging
        logger.debug("This is a DEBUG level log message");
        logger.debug("DEBUG log with parameters: {}, {}", "username", "admin");
        logger.debug(new Exception("Debug exception"), "DEBUG log with exception");
        
        // INFO level logging
        logger.info("Application started successfully");
        logger.info("User {} logged in", "zhangsan");
        logger.info(new Exception("Business exception"), "Exception occurred during business processing");
        
        // WARN level logging
        logger.warn("Warning: System memory usage exceeds 80%");
        logger.warn("Configuration item {} not found, using default value", "database.url");
        logger.warn(new Exception("Warning exception"), "Warning level exception information");
        
        // ERROR level logging
        logger.error("Database connection failed");
        logger.error("Critical business processing failed: {}", "order payment");
        logger.error(new RuntimeException("Severe exception"), "System encountered severe error");
        
        System.out.println("=== Basic logging demonstration completed ===\n");
    }

    /**
     * Test log rotation functionality
     */
    private static void testLogRotation(Logger logger) {
        System.out.println("=== Starting log rotation test ===");
        
        // Generate large logs to trigger rotation
        String largeMessage = "This is a very long log message used to test log rotation functionality. " +
                             "When a single log file size exceeds the set limit, the system will automatically " +
                             "create a new log file and compress the old log file as backup. This effectively " +
                             "controls log file size and prevents single files from becoming too large.";
        
        System.out.println("Generating large logs to trigger rotation...");
        
        // Write multiple large log messages
        for (int i = 1; i <= 40000; i++) {
            logger.info("Test log rotation - Message {}: {}", i, largeMessage);
            
            // Add some different level logs
            if (i % 5 == 0) {
                logger.warn("Warning message {}", i);
            }
            if (i % 7 == 0) {
                logger.error("Error message {}", i);
            }
        }
        
        System.out.println("Log rotation test completed. Please check the logs directory for files");
        System.out.println("=== Log rotation functionality test completed ===\n");
    }

    /**
     * Multi-thread logging test
     */
    public static void testMultiThreadLogging() {
        System.out.println("=== Starting multi-thread logging test ===");
        
        Logger logger = factory.getLogger("MultiThreadTest");
        
        // Create multiple threads to write logs simultaneously
        Thread[] threads = new Thread[5];
        for (int i = 0; i < threads.length; i++) {
            final int threadNum = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < 10; j++) {
                    logger.info("Thread {} - Message {}", threadNum, j);
                    try {
                        Thread.sleep(100); // Simulate processing time
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        logger.error("Thread interrupted", e);
                    }
                }
            });
        }
        
        // Start all threads
        for (Thread thread : threads) {
            thread.start();
        }
        
        // Wait for all threads to complete
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("Main thread interrupted", e);
            }
        }
        
        System.out.println("=== Multi-thread logging test completed ===\n");
    }
}