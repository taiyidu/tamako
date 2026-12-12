package com.taiyidu.taiyiducommon.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taiyidu.taiyiducommon.annotation.ReadingPositionCacheable;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 用于查询阅读进度的切面
 */
@Aspect
@Component
@Slf4j
public class ReadingPositionCacheAspect {

    // 注入 Redis 操作模板
    private final StringRedisTemplate redis;
    // 注入 JSON 转换工具（Spring Boot 默认自带 Jackson）
    private final ObjectMapper objectMapper;
    // SpEL 表达式解析器，用于解析注解上的 #bookId 这种占位符
    private final ExpressionParser parser = new SpelExpressionParser();
    // 获取方法参数名的工具
    private final ParameterNameDiscoverer nameDiscoverer = new DefaultParameterNameDiscoverer();

    // 构造器注入依赖
    public ReadingPositionCacheAspect(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    /**
     * 环绕通知：在目标方法执行前后执行自定义逻辑
     * @param pjp 代表被拦截的方法（ProceedingJoinPoint）
     * @param cacheable 获取方法上的注解实例（方便拿到注解里配置的 keyPrefix 等）
     */
    @Around("@annotation(cacheable)")
    public Object around(ProceedingJoinPoint pjp, ReadingPositionCacheable cacheable) throws Throwable {
        // 1. 获取被拦截方法的信息
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        Method method = sig.getMethod(); // 获取方法本身
        Object[] args = pjp.getArgs();   // 获取方法传入的实参（比如实参是 10L 和 20L）

        // 2. 准备上下文，为了解析注解上的 SpEL 表达式
        EvaluationContext ctx = new StandardEvaluationContext();
        // 获取方法的形参名字（比如代码里写的是 getProgress(long bookId, long readerId)）
        String[] paramNames = nameDiscoverer.getParameterNames(method);
        if (paramNames != null) {
            // 把形参名和实参值绑定起来，这样 #bookId 就能解析成实际的值 10L
            for (int i = 0; i < paramNames.length; i++) {
                ctx.setVariable(paramNames[i], args[i]);
            }
        }

        // 3. 动态解析注解上的 bookId 和 readerId（例如把 "#bookId" 解析成真实的 10L）
        Long bookId = evalLong(cacheable.bookId(), ctx);
        Long readerId = evalLong(cacheable.readerId(), ctx);

        // 如果解析失败（比如没加 -parameters 编译参数导致拿不到形参名），就不走缓存，直接放行查库
        if (bookId == null || readerId == null) {
            log.warn("ReadingPositionCacheable 参数解析失败, method={}", method.getName());
            return pjp.proceed(); // 执行原方法
        }



        // 4. 拼接 Redis 的 Key 和 Hash 的 Field
        // 最终 Key 类似：reading:pos:book:10，Field 就是读者 ID
        String redisKey = cacheable.keyPrefix() + bookId;
        String field = String.valueOf(readerId);

        // =================== 第一步：先查 Redis ===================
        try {
            // opsForHash().get() 返回的是 Object，用 (String) 强转一下消除警告
            String json = (String) redis.opsForHash().get(redisKey, field);

            // 如果 Redis 里有数据
            if (json != null) {
                // 把 JSON 字符串反序列化成 Java 对象（根据原方法的返回值类型）
                // 例如你的方法返回 ReadingPosition，这里就会转成 ReadingPosition 对象
                log.info("【缓存命中】 从 Redis 获取阅读数据, key={}, field={}", redisKey, field);
                return objectMapper.readValue(json, method.getReturnType());
            }
        } catch (Exception e) {
            // 如果 Redis 挂了，或者转 JSON 报错，记录日志，但不要让程序崩溃
            // 程序会继续往下走，去查数据库
            log.error("HGET 失败或反序列化失败, key={}, field={}", redisKey, field, e);
        }

        // =================== 第二步：Redis 没有，查数据库 ===================
        // pjp.proceed() 会真正去执行你原本写在 Service 里的查库代码
        Object result = pjp.proceed();

        // =================== 第三步：查到数据了，回填 Redis ===================
        if (result != null) {
            try {
                // 把查出来的对象转成 JSON 字符串
                String jsonStr = objectMapper.writeValueAsString(result);
                // 存入 Redis 的 Hash 结构中
                redis.opsForHash().put(redisKey, field, jsonStr);
            } catch (Exception e) {
                // 如果回填失败了，记录日志即可，不影响把 result 返回给前端
                log.error("回填 Redis 失败, key={}, field={}", redisKey, field, e);
            }
        }

        // 最后把数据库查到的结果返回给调用方
        return result;
    }

    /**
     * 辅助方法：使用 SpEL 解析器把表达式转成 Long 类型
     */
    private Long evalLong(String spel, EvaluationContext ctx) {
        try {
            Object v = parser.parseExpression(spel).getValue(ctx);
            return v == null ? null : Long.valueOf(v.toString());
        } catch (Exception e) {
            return null;
        }
    }
}