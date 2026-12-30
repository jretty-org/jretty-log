package org.apache.log4j;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Category 的级别判定委托正确性
 * （修复前：isWarnEnabled/isErrorEnabled/isEnabledFor(WARN|ERROR|FATAL) 均误委托 isInfoEnabled，
 *  getEffectiveLevel 兜底返回 WARN）
 */
public class CategoryIsEnabledTest {

    @Test
    public void testWarnErrorEnabledDelegateToWrapper() {
        Category cat = LogManager.getLogger(CategoryIsEnabledTest.class.getName() + ".cat1");
        org.jretty.log.Level old = org.jretty.log.LogFactory.LogManager.getThreshold();
        try {
            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.ERROR);
            assertTrue(cat.isErrorEnabled());
            assertFalse(cat.isWarnEnabled());
            assertFalse(cat.isInfoEnabled());
            assertFalse(cat.isDebugEnabled());

            // 修复前：isWarnEnabled()委托isInfoEnabled()，threshold=ERROR时两者都false恰好掩盖，
            // 用ALL与ERROR两个阈值才能区分出委托对象是否正确
            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.ALL);
            assertTrue(cat.isWarnEnabled());
            assertTrue(cat.isErrorEnabled());
            assertTrue(cat.isInfoEnabled());
        } finally {
            org.jretty.log.LogFactory.LogManager.setThreshold(old);
        }
    }

    @Test
    public void testIsEnabledForMapping() {
        Category cat = LogManager.getLogger(CategoryIsEnabledTest.class.getName() + ".cat2");
        org.jretty.log.Level old = org.jretty.log.LogFactory.LogManager.getThreshold();
        try {
            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.ERROR);
            // 修复前：WARN/ERROR/FATAL全部委托isInfoEnabled → 全部false（ERROR应可用）
            assertFalse(cat.isEnabledFor(org.apache.log4j.Level.WARN));
            assertTrue(cat.isEnabledFor(org.apache.log4j.Level.ERROR));
            assertTrue(cat.isEnabledFor(org.apache.log4j.Level.FATAL));
            assertTrue(cat.isEnabledFor(org.apache.log4j.Level.TRACE) == false);

            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.WARN);
            assertTrue(cat.isEnabledFor(org.apache.log4j.Level.WARN));
            assertTrue(cat.isEnabledFor(org.apache.log4j.Level.ERROR));
        } finally {
            org.jretty.log.LogFactory.LogManager.setThreshold(old);
        }
    }

    @Test
    public void testGetEffectiveLevel() {
        Category cat = LogManager.getLogger(CategoryIsEnabledTest.class.getName() + ".cat3");
        org.jretty.log.Level old = org.jretty.log.LogFactory.LogManager.getThreshold();
        try {
            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.WARN);
            // 修复前：threshold=WARN时isInfoEnabled=false直接返回WARN恰好对，
            // threshold=ERROR时也返回WARN（错，实际有效级别是ERROR）
            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.ERROR);
            assertEquals(org.apache.log4j.Level.ERROR, cat.getEffectiveLevel());

            org.jretty.log.LogFactory.LogManager.setThreshold(org.jretty.log.Level.ALL);
            // threshold=ALL时返回最细的启用级别（环境配置为TRACE或DEBUG均正确），
            // 修复前兜底逻辑可能返回WARN
            org.apache.log4j.Level eff = cat.getEffectiveLevel();
            assertTrue("effective level with ALL threshold should be TRACE/DEBUG but was " + eff,
                    eff.equals(org.apache.log4j.Level.TRACE) || eff.equals(org.apache.log4j.Level.DEBUG));
        } finally {
            org.jretty.log.LogFactory.LogManager.setThreshold(old);
        }
    }
}
