package org.slf4j;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

/**
 * MDC/MarkerFactory 修复验证：
 * 1. MDC不再静默no-op（回退到内置BasicMDCAdapter而非NOPMDCAdapter）
 * 2. 绑定类初始化失败（ExceptionInInitializerError）不再杀死类初始化
 */
public class MDCTest {

    @Test
    public void testPutGetRemove() {
        // 本jar自身就是binding，无org.slf4j.impl.StaticMDCBinder，
        // 修复前回退NOPMDCAdapter → put/get永远拿不到值
        MDC.put("traceId", "abc-123");
        assertEquals("abc-123", MDC.get("traceId"));
        MDC.remove("traceId");
        assertEquals(null, MDC.get("traceId"));
    }

    @Test
    public void testMarkerFactoryBasic() {
        Marker m1 = MarkerFactory.getMarker("MDCTest.M1");
        assertNotNull(m1);
        // 同名marker返回同一实例
        assertSame(m1, MarkerFactory.getMarker("MDCTest.M1"));
    }
}
