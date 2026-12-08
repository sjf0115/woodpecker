package com.data.woodpecker.config;

import com.data.woodpecker.api.interceptor.AuthenticationInterceptor;
import com.woodpecker.core.constant.WoodpeckerConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;

import java.util.Collections;
import java.util.Locale;

/**
 * Web MVC 配置。替代原 WebConfig（统一 CORS 到过滤器层）。
 * 1) 注册鉴权拦截器：拦截 /api/**，放行 /api/login（register 等由 @AuthIgnore 放行）；
 * 2) CorsFilter 在 Servlet 过滤器层处理跨域预检(OPTIONS)，先于拦截器执行，避免预检被鉴权拦截；
 * 3) CookieLocaleResolver 支持错误码消息的中英文国际化。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Bean
    public AuthenticationInterceptor authenticationInterceptor() {
        return new AuthenticationInterceptor();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authenticationInterceptor())
                .addPathPatterns(WoodpeckerConstants.BASE_API_PATH + "/**")
                .excludePathPatterns(WoodpeckerConstants.BASE_API_PATH + "/login");
    }

    @Bean(name = "localeResolver")
    public LocaleResolver localeResolver() {
        CookieLocaleResolver localeResolver = new CookieLocaleResolver();
        localeResolver.setCookieName(WoodpeckerConstants.LOCALE_LANGUAGE_COOKIE);
        localeResolver.setDefaultLocale(Locale.CHINA);
        localeResolver.setLanguageTagCompliant(false);
        return localeResolver;
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration());
        return new CorsFilter(source);
    }

    private CorsConfiguration corsConfiguration() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOriginPatterns(Collections.singletonList("*"));
        corsConfiguration.addAllowedHeader("*");
        corsConfiguration.addAllowedMethod("*");
        corsConfiguration.setAllowCredentials(true);
        return corsConfiguration;
    }
}
