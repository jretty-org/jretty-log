package org.jretty.log;

/**
 * 日志工厂接口
 * @author zollty
 * @since 2026-02-07
 */
public interface ILoggerFactory {

    Logger getLogger(String name);
}
