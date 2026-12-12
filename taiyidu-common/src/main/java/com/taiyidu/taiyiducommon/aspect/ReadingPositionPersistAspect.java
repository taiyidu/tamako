package com.taiyidu.taiyiducommon.aspect;

import cn.hutool.core.bean.BeanUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taiyidu.taiyiducommon.annotation.ReadingPositionPersist;
import com.taiyidu.taiyiducommon.domain.dto.ReadRecordDto;
import com.taiyidu.taiyiducommon.domain.dto.SaveReadRecordDto;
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
 * 用于操作redis缓存的切面，后面持久化会由task完成
 */
@Aspect
@Component
@Slf4j
public class ReadingPositionPersistAspect {

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final ExpressionParser parser = new SpelExpressionParser();
    private final ParameterNameDiscoverer nameDiscoverer = new DefaultParameterNameDiscoverer();

    public ReadingPositionPersistAspect(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(persist)")
    public Object around(ProceedingJoinPoint pjp, ReadingPositionPersist persist) throws Throwable {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        Method method = sig.getMethod();
        Object[] args = pjp.getArgs();

        // 1. 解析 SpEL 参数
        EvaluationContext ctx = new StandardEvaluationContext();
        String[] paramNames = nameDiscoverer.getParameterNames(method);
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length; i++) {
                ctx.setVariable(paramNames[i], args[i]);
            }
        }

        Long bookId = evalLong(persist.bookId(), ctx);
        Long readerId = evalLong(persist.readerId(), ctx);
        Object progressObj = parser.parseExpression(persist.progress()).getValue(ctx);


        // 如果参数解析失败，直接放行原方法，不记录缓存
        if (bookId == null || readerId == null || progressObj == null) {
            log.warn("ReadingPositionPersist 参数解析失败, method={}", method.getName());
            return pjp.proceed();
        }

        // 2. 先执行原方法（实际上现在是空的）
        Object result = pjp.proceed();

        // 3. 将进度写入 Redis (Hash 结构)
        try {
            String redisKey = persist.keyPrefix() + bookId;
            String field = String.valueOf(readerId);

//            //打个补丁
//            String jsonStr = progressObj.toString();
//            SaveReadRecordDto saveReadRecordDto = objectMapper.readValue(jsonStr, SaveReadRecordDto.class);
//            ReadRecordDto readRecordDto = BeanUtil.copyProperties(saveReadRecordDto, ReadRecordDto.class);
//            log.info("ReadingPositionPersist saveReadRecordDto={}", saveReadRecordDto);
//            String json = objectMapper.writeValueAsString(readRecordDto);

            String json = objectMapper.writeValueAsString(progressObj);
            // 存入 Hash：reading:pos:book:{bookId} -> {readerId}: "{json}"
            log.info("现在对redis进行操作 bookId={}, readerId={}", bookId, readerId);
            redis.opsForHash().put(redisKey, field, json);

            // 4. 标记脏数据，方便定时任务扫描并同步到数据库
            // 使用 Set 结构，存入格式为 "bookId:readerId"
            String dirtySetKey = "reading:pos:dirty";
            String dirtyMember = bookId + ":" + readerId;
            redis.opsForSet().add(dirtySetKey, dirtyMember);

        } catch (Exception e) {
            log.error("保存阅读进度到 Redis 失败, bookId={}, readerId={}", bookId, readerId, e);
            // 这里如果 Redis 挂了，你可以选择在这里直接抛异常或记录日志
            // 视你的业务要求而定，一般阅读进度丢失一次可以接受
        }

        return result;
    }

    private Long evalLong(String spel, EvaluationContext ctx) {
        try {
            Object v = parser.parseExpression(spel).getValue(ctx);
            return v == null ? null : Long.valueOf(v.toString());
        } catch (Exception e) {
            return null;
        }
    }
}