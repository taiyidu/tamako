package com.taiyidu.taiyiducommon.annotation;

import java.lang.annotation.*;

/**
 * 配合 @DistributedCacheable 使用的缓存失效注解。
 * 标注在写操作方法上，方法执行成功（且事务提交）后，
 * 按 cacheKey 表达式删除对应的 Redis 缓存，让下一次读请求自然回源。
 *
 * 使用示例：
 *   @DistributedCacheEvict(cacheKey = "'doc:new::showNewDoc'")
 *   @DistributedCacheEvict(cacheKey = "'doc:detail::' + #docId")
 *   @DistributedCacheEvict(cacheKey = "'doc:detail::*'", allEntries = true)
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DistributedCacheEvict {

    /**
     * 要删除的缓存 Key 表达式，支持 SpEL，可直接从方法参数取值。
     * 与 @DistributedCacheable 的 cacheKey 表达式规则保持一致。
     */
    String cacheKey();

    /**
     * 是否按模式批量删除（cacheKey 作为前缀/通配模式，如 "doc:detail::*"）。
     * false：精确删除单个 key；
     * true ：走 SCAN + UNLINK 批量删除，避免 KEYS 阻塞 Redis。
     */
    boolean allEntries() default false;

    /**
     * 是否在事务提交后执行删除。
     * 默认 true —— 强一致场景必须，避免“事务未提交先删缓存，并发读回填旧值”的脏数据窗口。
     * 若标注的方法不在事务中，切面会自动降级为方法执行完立即删除。
     */
    boolean afterCommit() default true;
}