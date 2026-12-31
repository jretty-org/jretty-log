jretty-log
==========

**Jretty-Log（Mlf4j，Monitoring Logging Facade for Java）** 是一个诞生于 2013 年、历经多年生产项目打磨的 Java 日志门面。它不只是一个门面：一个 jar 内置默认实现、全套桥接方案与日志监控统计，开箱即用、零配置起步，并且可以与官方 SLF4J + Logback **完全共存**。

The JrettyLog is a simple, generic and flexible logging library for Java, which can work with other logging frameworks, like log4j or logback. It is not only a facade, but also provides some useful decorations for common logging frameworks, such as log monitoring, online log viewer, configuration dynamic refreshing (See its extended library [log-monitor](http://www.zollty.com/log-monitor)).

## 核心特性

1. **简洁 API，零配置起步**——`LogFactory.getLogger()` 无参调用，自动以调用类的全限定名作为 logger 名称；不加任何配置时自动探测后端：classpath 有 logback 走 logback，有 log4j 走 log4j，否则内置控制台直接输出。
2. **`{}` 占位符 + 异常前置重载**——`log.error(e, "提示 {}", id)` 全新设计的 API，能给异常堆栈附加业务说明，实用指数 5 颗星。
3. **高性能路径**——2~10 个参数的专用重载避免数组构造；`isTraceEnabled()` 等惰性判断支撑代码块级控制；LocationAwareLogger 通道保证 caller data 精确定位到业务代码帧。
4. **灵活的级别控制**——全局 threshold、全局 globalLevel、包级 `logger.xxx=LEVEL` 三层控制，一行配置精确到一个包。
5. **配置热刷新**——`LogFactory.LogManager.refreshLogConfig(...)` 运行时生效，方法级 synchronized，级别与后端均可在线切换。
6. **内置日志调用统计**——Mlf4j（Monitoring Logging Facade for Java）理念：在日志入口统一埋点计数，天然适合日志量监控与异常次数告警。
7. **内置文件日志**——不依赖 logback 也能落盘：SimpleFileAppender 自动轮转 + ZIP 压缩归档 + 循环备份；CompositeLogger 一行路由"控制台 + 全量文件 + 错误文件"三路输出，包名白名单精确过滤。
8. **可扩展**——支持自定义 logger wrapper，日志拦截、过滤灵活可插拔；配套扩展库 [log-monitor](http://www.zollty.com/log-monitor) 提供 Web 控制台（在线查看日志、动态调级别、输出统计）。
9. **轻量无负担**——核心 jar 编译期零第三方依赖（logback/log4j 均为 provided 按需挂载，不污染你的依赖树），Java 8 编译目标、JDK API 用量限定在 Java 7 及以下（Animal Sniffer 门禁，老安卓设备友好），适配 Spring Boot 3.x，嵌入式/小工具/瘦环境友好。


## 三种使用模式

### 1. 独立模式（最简，一个 jar 走天下）

只引入 `jretty-log`，不配置任何东西——内置 ConsoleLogger 直接往控制台输出。适合小工具、脚本、嵌入式场景。

### 2. 共存模式（生产推荐）

`jretty-log` + 官方 `slf4j-api` + `logback-classic` 三者共存：你的业务代码用 jretty-log API 写日志，第三方框架（Spring、Netty……）的 SLF4J 日志照常工作，两套门面汇入**同一个 logback LoggerContext**，统一由 logback.xml 管理。核心包不含 org.slf4j 类，无类冲突，很多项目就是这么用的。

### 3. 替换模式（顶替 slf4j-api）

引入 `jretty-slf4j`（org.slf4j 复刻，1.7.26 API），原封不动保留 SLF4J 编程接口，后端切换为 jretty-log（Console/Log4j 等）。适合不需要 logback、想要更轻后端的场景。


## 快速开始

```xml
<dependency>
    <groupId>org.jretty</groupId>
    <artifactId>jretty-log</artifactId>
    <version>1.2.2</version>
</dependency>
```

```java
public class Demo {
    // 无参：自动以调用类名作为 logger 名称
    private static final Logger log = LogFactory.getLogger();

    public void query(int id) {
        try {
            queryById(id);
        } catch (Exception e) {
            // 异常前置：业务说明与堆栈同条输出，这是 SLF4J 给不了的签名
            log.error(e, "queryById failed, id={}", id);
        }
        log.debug("poll got {} records from {}", count, source); // 2 参专用重载，不建数组
    }
}
```

到此即可运行——没有任何强制配置文件。需要调整时，往 classpath 根目录放一个 `jretty-log.properties`（或使用内置默认的 `jretty-log-default.properties`）：

```properties
# 全局配置：级别[,后端]；后端可选 STDOUT / LOG4J / LOGBACK
rootLogger=DEBUG,STDOUT

# 包级精确控制（parentLoggers）
logger.org.hibernate=INFO
logger.com.mycompany.dao=TRACE

# 控制台输出细节
appender.STDOUT.layout.className=simple
appender.STDOUT.layout.showThread=true
```

运行时热刷新（改级别不用重启）：

```java
// 方式一：从 classpath 重新加载配置文件
LogFactory.LogManager.refreshLogConfig("jretty-log.properties");

// 方式二：直接注入 Map——来源随意：DB、ZooKeeper、HTTP 配置中心……
LogFactory.LogManager.refreshLogConfig(loadConfigFromMyConfigCenter());
```


## 内置文件日志与组合路由（不需要 logback 也能落盘）

不想碰 logback.xml / log4j.xml 也能把日志写到文件——核心 jar 自带完整的文件日志能力，纯 properties 配置。

### FileLoggerFactory：直接把日志落到文件

```java
// 指定日志文件路径创建工厂，该工厂产出的所有Logger写入同一个文件
FileLoggerFactory factory = new FileLoggerFactory("./logs/app.log");
Logger log = factory.getLogger(MyClass.class);

log.info("Application started");
log.error(e, "queryById failed, id={}", id);

// 轮转策略全部可配
factory.setMaxFileSize(100 * 1024 * 1024); // 单文件上限，默认100MB
factory.setMaxBackupIndex(999);            // 备份个数，循环复用
factory.setCompressBackup(true);           // 旧文件ZIP压缩归档
factory.setGlobalLevel("INFO");

factory.shutdown(); // 应用退出前关闭资源
```

自动轮转：单文件到达上限后自动切换新文件，旧文件压缩为 `app-000.log.zip`、`app-001.log.zip`……循环复用最多 999 个备份，磁盘占用可控。

### CompositeLogger：控制台 + 全量文件 + 错误文件，一次到位

```java
// INFO 及以下走控制台与全量文件；WARN 及以上额外写入错误文件——
// 告警排查时只需要盯一个 error.log
CompositeLogger log = new CompositeLogger("com.mycompany.service.OrderService");
log.info("order created, id={}", orderId);          // 控制台 + 全量文件
log.error(e, "pay failed, orderId={}", orderId);    // 控制台 + 全量文件 + 错误文件
```

也可以通过配置整体接管——LogFactory 支持任意实现了 `LoggerSupport` 接口的自定义后端类，直接把 rootLogger 指向它：

```properties
rootLogger=TRACE,org.jretty.log.CompositeLogger

appender.CompositeLogger.appLogPath=./logs/app.log         # 全量文件
appender.CompositeLogger.errorLogPath=./logs/error.log     # 错误文件
appender.CompositeLogger.appLogLevel=DEBUG                 # 全量文件级别
appender.CompositeLogger.errorLogLevel=WARN                # 错误文件级别
appender.CompositeLogger.appLoggerPrefixes=com.mycompany   # 包名白名单：只有这些包的日志写全量文件
```

包名白名单让"全量文件"只记录业务包的日志，第三方框架的噪音自动排除；错误文件不受白名单限制，WARN 以上始终落盘。这正是 jretty-log 可扩展性的体现——想自定义路由策略，实现一个 LoggerSupport 接口即可接入。


## 内置监控统计（SLF4J 没有的维度）

这是 jretty-log 的立身之本（见下文"设计初衷"）：在门面入口统一埋点，每个 logger 的各级别调用次数开箱可得——

```java
Map<String, LoggerExeInfo> stats = LoggerManager.getLoggerExeMap();
for (LoggerExeInfo info : stats.values()) {
    System.out.println(info.getName()
            + " info=" + info.getInfoCount()
            + " warn=" + info.getWarnCount()
            + " error=" + info.getErrorCount());
}
```

配合扩展库 [log-monitor](http://www.zollty.com/log-monitor)，可以像阿里 Druid 那样在 Web 控制台里实时查看、控制全项目的日志输出。


## 模块说明

| 模块 | 版本 | 作用 |
|---|---|---|
| `jretty-log` | 1.2.2 | 核心：门面 API + 内置实现（STDOUT/LOG4J/LOGBACK）+ 配置/监控 |
| `jretty-log4j` | 1.7.21 | log4j-over-jretty：把 log4j 1.x API 的日志收编到 jretty-log |
| `jretty-commons-logging` | 1.2.0 | JCL 收编：Apache Commons Logging 统一到 jretty-log |
| `jretty-slf4j` | 1.7.26 | org.slf4j 复刻：顶替 slf4j-api，保留 SLF4J 编程接口 |


## 稳定性

- **2013 年至今**持续演进（起源于对 log4j 1.x 的监控改造，详见下文设计初衷），多年生产项目实际使用；
- 关键路径经过系统化加固与测试：配置解析、各级别 `isXxxEnabled` 判定、三大桥接模块行为、占位符与异常格式化等核心路径均有单元测试覆盖（50+ 用例）；
- Logger 缓存、配置刷新等共享状态采用 `ConcurrentHashMap` / `synchronized` 保障线程安全。


## 设计初衷

### 1、在嵌入式项目中，需要独立的日志接口，不依赖于具体的日志实现

我们的项目，不能直接依赖第三方日志库（比如 log4j、logback）。正是由于类似的需求，log4j 的创始人于 2012 年又创造了日志门面工具 slf4j，但当时由于 slf4j 使用得不多以及一些其他原因，我们没有选用它。

### 2、我们需要动态的控制、监控日志的输出

需要在日志的入口处进行监控，做成像阿里数据源连接池 Druid 那样的在线监控。当时的方法一是直接改造 log4j，然后重新打包。方法二是在 log4j 的基础上再包一层，不改动 log4j 就能控制所有的日志。我们选择了后者。这就是 jretty-log 的原型。jretty-log 做出来后，首先兼容了 log4j，并且在配套的 log-monitor 中，能够对 log4j 进行全面的监控，比如，能够看到整个项目运行时的所有 logger 及状态，能够对这些 logger 的输出级别进行精确控制，能够统计日志输出的次数、频率等。

### 3、提高日志库的易用性和性能

时值 2013 年，日志记录工具仍然以 log4j 1.2 为主流，但是 logback+slf4j 崛起，主打性能的提升。同样，作为一个全新的日志工具，jretty-log 也在前辈 log4j 的基础上，尽最大力量提高性能。要知道，日志 API 作为使用非常频繁的 API，即便有丝微的性能提高，都是很可观的。同样，这么高频使用的 API，易用性更是非常重要。

1. jretty-log 改进了日志 API，记录方式更易用，比如 `Logger log = LogFactory.getLogger()`，通过反射自动获取类名作为 logger 名称；比如 `log.error(e, msgPattern, args...)`，这个 API 是全新设计的，能够给异常堆栈信息添加额外的说明，比如记录发生异常时的参数信息，实用指数 5 颗星。
2. jretty-log 改进了日志 API，记录方式更高效，比如 `logger.debug(msgPattern, arg...)` 配合 `logger.debug(msgPattern, arg1, arg2)`，让 2 个参数的调用无需再转换成数组形式，有一定性能优势。
3. jretty-log 配置简单，支持自动识别项目中的日志框架（log4j、logback），可以零配置，支持配置的扩展（比如从数据库，或者远程的 zk 配置中心获取配置）。
4. jretty-log 扩展性极强，不但天生支持日志监控，还支持自定义 logger wrapper，日志拦截、过滤之类的功能非常灵活。


## 为什么不是"重复造轮子"？

jretty-log诞生于2013年，那是Log4j 1.x主导的时代，那时SLF4J也才诞生不久，我在开发公司级日志组件的时候，做了很多的独立设计，这些设计与SLF4J不同，但我也需要日志门面功能，所以借鉴了它的一些设计。
因此，SLF4J 解决了"门面"问题，但它在工程实践中功能单一，而jretty-log 则融入了更多工程实践需求（如日志监控、日志量统计、日志配置动态刷新、日志桥接、日志门面与实现分离等），并对SLF4J进行了以下改进：

| SLF4J 生态里真实存在的痛点 | jretty-log 的答案 |
|---|---|
| StaticLoggerBinder 绑定地狱：绑定冲突（Multiple bindings）、绑定缺失（Failed to load StaticLoggerBinder）、悄然降级为 NOP | 没有任何 classpath 绑定魔法，后端由一行配置或自动探测显式决定，出问题时报错清晰可定位 |
| 门面 + 绑定至少两个 jar，还要小心翼翼管理它们的版本 | **一个 jar 全家桶**：门面 + 内置 ConsoleLogger 实现 + 三大桥接模块，单 jar 即可运行 |
| `error(String, Object...)` 中 Throwable 只能放在最后，且不参与占位符，异常日志"信息与堆栈割裂" | **异常前置签名**：`log.error(e, "queryById failed, id={}", id)`，业务说明与异常堆栈天然同条输出 |
| 多参数调用必须构造 `Object[]`，高频日志产生额外分配 | **2~10 参专用重载**：`log.debug(msg, a, b)` 直达，不构造数组 |
| 门面只是转发器，想统计日志量只能改代码到处埋点 | **内置调用统计（Mlf4j 理念）**：`LoggerManager.getLoggerExeMap()` 提供每个 logger 各级别的累计调用次数，日志监控是这个项目的立身之本 |
| logback.xml / log4j.xml 配置沉重，改配置要重启或依赖外部组件 | **一个 properties 文件 + 运行时热刷新**：`refreshLogConfig` 支持从 classpath 文件或任意 `Map`（DB、ZooKeeper、配置中心）注入 |
| 收编第三方日志要再拖一串 xxx-over-slf4j、log4j-over 的包 | 内置 `jretty-log4j`（log4j 1.x 收编）、`jretty-commons-logging`（JCL 收编）、`jretty-slf4j`（slf4j-api 复刻） |

还有一条最重要的设计事实：**jretty-log 核心包不含任何 `org.slf4j` 类**，它与官方 slf4j-api + logback 可以同时出现在同一个应用里，两套门面的日志汇入**同一个 logback LoggerContext**——它不是要"取代你现有的日志体系"，而是多一个顺手、可靠的选择。别人的项目用别人的，你的项目用你自己的，互不干扰。


## 更多文档

- Wiki：https://github.com/jretty-org/jretty-log/wiki
- API Docs：http://www.jretty.com/jretty-log/apidocs/

--------------------------

License
-------

Apache License 2.0

Author: Zollty (zollty@163.com, http://blog.zollty.com)
