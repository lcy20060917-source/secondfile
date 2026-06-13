package com.md.baseplatform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Thymeleaf 页面控制器——返回模板视图，前端通过 AJAX 调用 REST API。
 */
@Controller
public class PageController {

    /** 登录页 */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** 无人机列表页 */
    @GetMapping({"/drones", "/drones/"})
    public String droneList() {
        return "drone-list";
    }

    /** 新增无人机页 */
    @GetMapping("/drones/new")
    public String droneCreate(Model model) {
        model.addAttribute("isEdit", false);
        return "drone-form";
    }

    /** 编辑无人机页 */
    @GetMapping("/drones/{id}/edit")
    public String droneEdit(@PathVariable("id") Long id, Model model) {
        model.addAttribute("isEdit", true);
        model.addAttribute("droneId", id);
        return "drone-form";
    }
}
