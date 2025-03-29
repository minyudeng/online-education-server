package net.dmy.authservice.controller;

import net.dmy.authservice.feign.UserFeign;
import net.dmy.common.entity.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dmy
 * @date 2025−03−28
 */
@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserFeign userFeign;

    @GetMapping("/login")
    public Result login() {
        return Result.success("login success" + " " + userFeign.test());
    }
    @GetMapping("/register")
    public String register() {
        return "register";
    }
}