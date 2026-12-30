package org.jretty.log;

public class CompositeLoggerDemo {

    static Logger defaultLogger = LogFactory.getLogger();
    static CompositeLogger createLogger;
//
//    static Logger defaultLogger = createLogger.newInstance("org.jretty.log.CompositeLoggerDemo");


    public static void main(String[] args) {
        System.out.println("=== 组合Logger演示 ===\n");
        createLogger = new CompositeLogger();

        // 演示不同包名的日志路由
        demonstratePackageRouting();

        // 演示不同级别的日志路由
        demonstrateLevelRouting(defaultLogger);


        System.out.println("\n=== 演示完成 ===");
    }

    /**
     * 演示基于包名的日志路由
     */
    private static void demonstratePackageRouting() {
        System.out.println("--- 基于包名的日志路由演示 ---");

        // 测试不同包的日志输出
        CompositeLoggerDemo.PackageTestClass.testLogging();
    }

    /**
     * 演示基于日志级别的路由
     */
    private static void demonstrateLevelRouting(Logger logger) {
        System.out.println("\n--- 基于日志级别的路由演示 ---");

        System.out.println("TRACE级别日志（仅控制台）:");
        logger.trace("这是一条TRACE级别的跟踪日志");

        System.out.println("\nDEBUG级别日志（仅控制台）:");
        logger.debug("这是一条DEBUG级别的调试日志");

        System.out.println("\nINFO级别日志（仅控制台）:");
        logger.info("这是一条INFO级别的信息日志");

        System.out.println("\nWARN级别日志（文件+控制台）:");
        logger.warn("这是一条WARN级别的警告日志");

        System.out.println("\nERROR级别日志（文件+控制台）:");
        logger.error("这是一条ERROR级别的错误日志");
    }

    /**
     * 模拟不同包的测试类
     */
    static class PackageTestClass {
        public static void testLogging() {
            // 模拟不同包的调用栈
            simulatePackageCall("org.jretty.log.test", "测试包日志");
            simulatePackageCall("org.jretty.log.prod", "生产包日志");
            simulatePackageCall("com.thirdparty.library", "第三方包日志");
        }

        private static void simulatePackageCall(String packageName, String message) {
            Logger logger = createLogger.newInstance(packageName + ".CompositeLoggerDemo");
            System.out.printf("\n模拟 %s 包调用:%n", packageName);
            // 这里通过反射或其他方式模拟不同包的调用
            logger.info(String.format("[%s] %s", packageName, message));
        }
    }

}
