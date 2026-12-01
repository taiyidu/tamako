package com.taiyidu.taiyiducommon.aspect;

import com.taiyidu.taiyiducommon.annotation.DistributedCacheEvict;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class DistributedCacheEvictAspect {

    private final RedisTemplate<String, Object> redisTemplate;

    private final ExpressionParser parser = new SpelExpressionParser();
    private final ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    @Around("@annotation(distributedCacheEvict)")
    public Object around(ProceedingJoinPoint pjp, DistributedCacheEvict distributedCacheEvict) throws Throwable {
        // 1. 先执行业务方法（数据库更新），异常直接抛出不删缓存
        Object result = pjp.proceed();

        // 2. 解析 SpEL 生成待删除的 cacheKey
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        Object[] args = pjp.getArgs();

        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(
                null, method, args, parameterNameDiscoverer);

        String cacheKey = parser.parseExpression(distributedCacheEvict.cacheKey())
                .getValue(context, String.class);

        // 3. 封装删除动作
        Runnable evictTask = () -> {
            try {
                if (distributedCacheEvict.allEntries()) {
                    // 批量删除：用 SCAN + UNLINK，不能直接用 KEYS
                    evictByPattern(cacheKey);
                } else {
//                    缓存更新
                    log.info("缓存更新，cacheKey={}", cacheKey);
                    redisTemplate.delete(cacheKey);
                }
                log.info("缓存已删除，cacheKey={}, allEntries={}", cacheKey, distributedCacheEvict.allEntries());
            } catch (Exception e) {
                // 删除失败不能影响主流程，记录日志 + 依赖 TTL 兜底
                log.error("缓存删除失败，cacheKey={}", cacheKey, e);
            }
        };

        // 4. 按需挂到事务提交后执行
        if (distributedCacheEvict.afterCommit()
                && TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    evictTask.run();
                }
            });
        } else {
            evictTask.run();
        }

        return result;
    }

    /**
     * 按模式批量删除。RedisTemplate 默认不支持 SCAN 分页，
     * 这里给出思路骨架：实际请替换为你自定义 Redis API 中的 scan+unlink 实现。
     */
    private void evictByPattern(String pattern) {
        // 如果 Redis 是单机：可用 scan 迭代
        // 如果是 Cluster：需要对每个节点分别 scan
        // 删除时优先用 UNLINK（异步删除），避免大 key 阻塞主线程
        //
        // 示例（单机思路）：
        // Set<String> keys = new HashSet<>();
        // ScanOptions options = ScanOptions.scanOptions().match(pattern).count(500).build();
        // try (Cursor<String> cursor = redisTemplate.scan(options)) {
        //     while (cursor.hasNext()) { keys.add(cursor.next()); }
        // }
        // if (!keys.isEmpty()) { redisTemplate.unlink(keys); }
        //
        // 由于 RedisTemplate 的 scan 在集群下能力有限，
        // 建议直接把这段逻辑下沉到你的自定义 Redis API 中统一实现。
        throw new UnsupportedOperationException("请在你的自定义 Redis API 中实现 scan+unlink 批量删除");
    }
}