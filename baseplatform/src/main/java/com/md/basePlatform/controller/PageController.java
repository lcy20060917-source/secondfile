package com.md.baseplatform.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * SPA 回退控制器，将前端路由路径转发到 index.html，由 Vue hash 路由接管。
 */
@Controller
public class PageController implements ErrorController {

    @RequestMapping({ "/login", "/drones", "/drones/**" })
    public String forwardIndex() {
        return "forward:/index.html";
    }

    @Override
    public String getErrorPath() {
        return "/error";
    }
}
