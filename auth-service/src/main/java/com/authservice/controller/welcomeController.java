package com.authservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/welcome")
public class welcomeController {

         //   http://localhost:8084/api/v1/welcome/message
    @GetMapping("/message")
    public String welcome(){
        return "Welcome page";
    }


           //   http://localhost:8084/api/v1/welcome/hello
    @GetMapping("/hello")
    public String hello(){
        return "hello";
    }
}
