# SimpleFileAppender 配置说明

## 功能特性

SimpleFileAppender 是一个基于文件的日志追加器，具有以下主要功能：

1. **文件日志输出**：将日志直接输出到指定的文件中
2. **自动轮转**：当日志文件达到指定大小时自动切换到新文件
3. **压缩备份**：对轮转的旧文件进行ZIP压缩存储
4. **循环写入**：支持最多999个备份文件的循环使用
5. **灵活配置**：提供丰富的配置选项

## 配置参数

### 核心配置

| 参数名 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| logFilePath | String | "./logs/app.log" | 日志文件路径 |
| maxFileSize | long | 104857600 (100MB) | 单个日志文件最大大小 |
| maxBackupIndex | int | 999 | 最大备份数量 |
| compressBackup | boolean | true | 是否压缩备份文件 |

### 显示配置

| 参数名 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| globalLevel | String | "DEBUG" | 全局日志级别 |
| showThread | boolean | false | 是否显示线程名 |
| classNameLayout | String | null | 类名显示格式("simple"表示简短格式) |
| lineLengthLimit | int | 32000 | 单行日志最大长度 |
| showMeta | boolean | true | 是否显示元数据(时间、级别等) |

## 使用方法

### 1. 基本使用

```java
// 创建工厂时指定日志文件路径
FileLoggerFactory factory = new FileLoggerFactory("./logs/app.log");

// 获取文件日志实例
Logger logger = factory.getLogger(MyClass.class);

// 记录日志（异常前置，与业务说明同条输出）
logger.info("这是一条信息日志");
logger.error(exception, "这是一条错误日志, id={}", id);
```

### 2. 配置示例

```java
// 创建工厂（构造时指定日志文件路径）
FileLoggerFactory factory = new FileLoggerFactory("./logs/myapp.log");

// 设置文件大小限制为50MB
factory.setMaxFileSize(50 * 1024 * 1024);

// 设置最大备份数为100
factory.setMaxBackupIndex(100);

// 启用压缩备份
factory.setCompressBackup(true);

// 设置日志级别
factory.setGlobalLevel("INFO");

// 显示线程信息
factory.setShowThread(true);

// 应用结束时关闭资源
factory.shutdown();
```

### 3. 日志轮转机制

当满足以下条件时会触发日志轮转：

1. 当前日志文件大小 >= maxFileSize
2. 系统会执行以下操作：
   - 关闭当前文件写入器
   - 将当前文件压缩为 ZIP 格式（compressBackup=false 时改为重命名归档，避免原文件持续超限）
   - 文件名格式：`原文件名-000.原扩展名.zip`（编号从000开始递增）
   - 创建新的日志文件继续写入
   - 备份编号循环复用（编号到达 maxBackupIndex 后归零，覆盖同编号的旧备份）

### 4. 文件命名规则

- **当前日志文件**：`app.log`
- **备份文件**：`app-000.log.zip`, `app-001.log.zip`, ..., `app-999.log.zip`（compressBackup=false 时为 `app-000.log` 等重命名归档）
- **循环机制**：编号到达 maxBackupIndex 后归零，从头覆盖同编号的旧备份，磁盘占用始终有上限

## 注意事项

1. **线程安全**：SimpleFileAppender 内部实现了线程同步，可以安全地在多线程环境中使用

2. **资源管理**：应用结束时应调用 `FileLoggerFactory.shutdown()` 来正确关闭所有日志资源

3. **磁盘空间**：请确保有足够的磁盘空间存储日志文件和压缩备份

4. **性能考虑**：频繁的日志轮转会带来一定的性能开销，建议根据实际需求合理设置文件大小限制

5. **目录权限**：确保应用程序有权限在指定目录创建和写入文件

## 示例代码

完整的使用示例请参考 `SimpleFileAppenderDemo.java` 文件。

## 故障排除

### 常见问题

1. **日志文件无法创建**
   - 检查目录权限
   - 确认磁盘空间充足
   - 验证路径格式正确

2. **日志轮转不工作**
   - 确认文件大小设置合理
   - 检查是否有足够的磁盘空间
   - 查看是否有文件锁定问题

3. **压缩失败**
   - 检查ZIP库是否可用
   - 确认临时文件权限
   - 查看磁盘空间是否充足

### 日志查看

可以通过以下方式查看日志状态：
- 检查控制台错误输出
- 查看生成的日志文件
- 监控磁盘空间使用情况