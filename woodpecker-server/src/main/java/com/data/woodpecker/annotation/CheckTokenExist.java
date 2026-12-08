package com.data.woodpecker.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标注在 Controller 方法上，表示需要校验长期 AccessToken 是否存在（存在方放行）。
 * 由 AuthenticationInterceptor 结合 AccessTokenService.checkTokenExist 使用。
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface CheckTokenExist {
}
