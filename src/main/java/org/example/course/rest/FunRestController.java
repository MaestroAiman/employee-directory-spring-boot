package org.example.course.rest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FunRestController {

    @Value("${coach.name}")
    private String name;

    @GetMapping("/")
    public String myHello() {
        return "Hello " + name;
    }

    @GetMapping("/workout")
    public String  myWorkout() {
        return "Work Hard " + name;
    }
}
