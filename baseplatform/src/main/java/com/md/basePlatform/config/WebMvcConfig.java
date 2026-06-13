package com.md.baseplatform.config;

import com.md.baseplatform.interceptor.RequestLogInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置，注册请求日志拦截器。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    private final RequestLogInterceptor requestLogInterceptor;

    public WebMvcConfig(RequestLogInterceptor requestLogInterceptor) {
        this.requestLogInterceptor = requestLogInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestLogInterceptor)
            .addPathPatterns("/**")
            .excludePathPatterns("/static/**", "/api/auth/login", "/error");
    }
}
