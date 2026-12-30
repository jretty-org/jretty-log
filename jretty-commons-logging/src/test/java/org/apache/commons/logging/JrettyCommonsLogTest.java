package org.apache.commons.logging;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * JrettyCommonsLog 的 isWarnEnabled/isErrorEnabled/isFatalEnabled 委托正确性
 * （修复前：三个方法恒返回true，底层关闭WARN/ERROR后调用方的保护判断失效）
 */
public class JrettyCommonsLogTest {

    @Test
    public void testWarnErrorFatalDelegate() {
        Log log = LogFactory.getLog(JrettyCommonsLogTest.class.getName() + ".commons");
        org.jretty.log.Level old = org.jretty.log.LogFactory.LogManager.getThreshold();
        try {
            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.WARN);
            assertTrue(log.isWarnEnabled());
            assertTrue(log.isErrorEnabled());
            assertTrue(log.isFatalEnabled());
            assertFalse(log.isInfoEnabled());

            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.OFF);
            assertFalse(log.isWarnEnabled());
            assertFalse(log.isErrorEnabled());
            // FATAL与ERROR同级（commons-logging映射规则）
            assertFalse(log.isFatalEnabled());
        } finally {
            org.jretty.log.LogFactory.LogManager.setThreshold(old);
        }
    }
}
