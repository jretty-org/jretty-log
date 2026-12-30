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
 * FileLoggerFactory白名单功能演示和测试
 * 
 * @author zollty
 * @since 2026-02-07
 */
public class FileLoggerFactoryWhiteListDemo {
    
    public static void main(String[] args) {
        System.out.println("=== FileLoggerFactory白名单功能演示 ===\n");
        
        // 初始化工厂
        FileLoggerFactory factory = new FileLoggerFactory("./logs/demo.log");
        
        System.out.println("1. 默认情况下（无白名单）：所有logger都能正常工作");
        testLoggers(factory, "com.example.app", "org.test.utils", "random.name");
        
        System.out.println("\n2. 启用白名单模式：只允许com.example和org.test前缀");
        factory.enableWhiteList("com.example", "org.test");
        testLoggers(factory, "com.example.app", "org.test.utils", "random.name");
        
        System.out.println("\n3. 禁用白名单模式：恢复默认行为");
        factory.disableWhiteList();
        testLoggers(factory, "com.example.app", "org.test.utils", "random.name");
        
        System.out.println("\n4. 测试不同前缀匹配");
        factory.enableWhiteList("com", "org.apache");
        testLoggers(factory, "com.example", "com.test", "org.apache.commons", "org.springframework");
        
        // 清理资源
        factory.shutdown();
        System.out.println("\n=== 演示完成 ===");
    }
    
    private static void testLoggers(FileLoggerFactory factory, String... names) {
        for (String name : names) {
            Logger logger = factory.getLogger(name);
            System.out.printf("Logger名称: %-20s | 类型: %-15s | isEnabled: trace=%-5s debug=%-5s info=%-5s%n", 
                name, 
                logger.getClass().getSimpleName(),
                logger.isTraceEnabled(),
                logger.isDebugEnabled(),
                logger.isInfoEnabled()
            );
            
            // 尝试记录一些日志
            logger.info("这是一条测试信息日志");
            logger.debug("这是一条测试调试日志");
            logger.error("这是一条测试错误日志");
        }
    }
}