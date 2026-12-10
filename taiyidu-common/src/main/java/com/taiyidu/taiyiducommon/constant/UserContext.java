package com.taiyidu.taiyiducommon.constant;

import com.taiyidu.taiyiducommon.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 获取用户的信息
 */
public class UserContext {
    public static Long getUserId(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new BusinessException(401,"用户未登录");
        }
        String principalStr = String.valueOf(auth.getPrincipal());
        if (!(principalStr != null && !principalStr.isEmpty())) {
            throw new BusinessException(401,"用户未登录");
        }
        return Long.valueOf(principalStr);
    }
}
