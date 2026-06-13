package com.md.baseplatform.config;

import com.md.baseplatform.security.SimpleRealm;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Shiro 安全配置——Realm、过滤链和注解式鉴权。
 */
@Configuration
public class ShiroConfig {

    @Bean
    public SimpleRealm simpleRealm() {
        return new SimpleRealm();
    }

    @Bean
    public SecurityManager securityManager(SimpleRealm simpleRealm) {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(simpleRealm);
        return securityManager;
    }

    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager) {
        ShiroFilterFactoryBean bean = new ShiroFilterFactoryBean();
        bean.setSecurityManager(securityManager);
        bean.setLoginUrl("/login");

        Map<String, String> chains = new LinkedHashMap<String, String>();
        // 静态页面和登录接口公开访问
        chains.put("/", "anon");
        chains.put("/login", "anon");
        chains.put("/drones/**", "anon");
        chains.put("/api/auth/login", "anon");
        // 其余 API 需登录
        chains.put("/api/**", "authc");
        chains.put("/error", "anon");
        bean.setFilterChainDefinitionMap(chains);
        return bean;
    }

    /** 启用 @RequiresRoles 等注解 */
    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(SecurityManager securityManager) {
        AuthorizationAttributeSourceAdvisor advisor = new AuthorizationAttributeSourceAdvisor();
        advisor.setSecurityManager(securityManager);
        return advisor;
    }
}
