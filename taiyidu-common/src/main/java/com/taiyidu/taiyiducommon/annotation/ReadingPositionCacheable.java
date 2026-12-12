package com.taiyidu.taiyiducommon.annotation;

import java.lang.annotation.*;

/**
 * 读取阅读进度
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ReadingPositionCacheable {
    String bookId() default "#bookId";
    String readerId() default "#readerId";
    /** 本地缓存 TTL 秒，多节点部署建议 1~3 */
    int localTtlSeconds() default 2;
    String keyPrefix() default "reading:pos:book:";
}