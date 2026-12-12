package com.taiyidu.taiyiducommon.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 持久化保存阅读进度
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ReadingPositionPersist {
    String bookId() default "#bookId";
    String readerId() default "#readerId";
    String progress() default "#progress";
    String keyPrefix() default "reading:pos:book:";
    /** 是否立即写 Redis。false 则只标脏，由定时 flush 批量写（更省 Redis 调用） */
    boolean immediate() default true;
}