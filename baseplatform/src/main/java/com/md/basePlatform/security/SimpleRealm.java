package com.md.baseplatform.security;

import java.util.HashSet;
import java.util.Set;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;

/**
 * Shiro 认证域（演示用硬编码账号）。
 * 生产环境应替换为数据库-backed Realm。
 *
 * 演示账号：admin / admin123（角色 ADMIN），viewer / viewer123（角色 VIEWER）。
 */
public class SimpleRealm extends AuthorizingRealm {

    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        String username = (String) principals.getPrimaryPrincipal();
        Set<String> roles = new HashSet<String>();
        if ("admin".equals(username)) {
            roles.add("ADMIN");
        } else {
            roles.add("VIEWER");
        }
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
        info.setRoles(roles);
        return info;
    }

    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        UsernamePasswordToken upToken = (UsernamePasswordToken) token;
        String username = upToken.getUsername();
        if (!"admin".equals(username) && !"viewer".equals(username)) {
            throw new AuthenticationException("账号不存在");
        }
        String password = "admin".equals(username) ? "admin123" : "viewer123";
        return new SimpleAuthenticationInfo(username, password, getName());
    }
}
