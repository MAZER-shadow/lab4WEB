package se.ifmo.spring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PageController {
    @RequestMapping({ "/main","/"})
    public String test() {
        return "index.html";
    }
}