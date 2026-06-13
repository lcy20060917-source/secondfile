package com.md.baseplatform.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 请求日志拦截器，记录每次请求的 URI、方法、IP 和耗时，并对敏感参数脱敏。
 */
@Component
public class RequestLogInterceptor implements HandlerInterceptor {
    private static final Logger LOG = LoggerFactory.getLogger(RequestLogInterceptor.class);
    private static final String START_TIME = "request-start-time";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME, System.currentTimeMillis());
        LOG.info("Incoming request uri={}, method={}, ip={}, query={}",
            request.getRequestURI(),
            request.getMethod(),
            request.getRemoteAddr(),
            maskSensitive(request.getQueryString()));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Object start = request.getAttribute(START_TIME);
        long cost = start == null ? -1 : (System.currentTimeMillis() - (Long) start);
        LOG.info("Completed request uri={}, status={}, costMs={}",
            request.getRequestURI(), response.getStatus(), cost);
    }

    /** 对查询参数中的 password 字段进行脱敏 */
    private String maskSensitive(String query) {
        if (query == null) {
            return "";
        }
        return query.replaceAll("(?i)(password=)([^&]*)", "$1******");
    }
}
