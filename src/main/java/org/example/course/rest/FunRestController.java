package org.example.course.rest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FunRestController {

    @Value("${coach.name}")
    private String name;

    // myHello()/@GetMapping("/") a ete retire (section 6) : "/" doit maintenant rediriger vers
    // /employees (voir HomeController), et Spring refuse deux handlers sur la meme route.
    @GetMapping("/workout")
    public String  myWorkout() {
        return "Work Hard " + name;
    }
}
