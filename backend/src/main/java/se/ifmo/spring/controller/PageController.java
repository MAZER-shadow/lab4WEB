package se.ifmo.spring.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class PageController {

    @GetMapping(value = {"/", "/main"}, produces = MediaType.TEXT_HTML_VALUE)
    public Mono<Resource> index() {
        return Mono.just(new ClassPathResource("static/index.html"));
    }
}