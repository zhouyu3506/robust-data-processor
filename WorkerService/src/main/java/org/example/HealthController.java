package org.example;

@org.springframework.web.bind.annotation.RestController
public class HealthController {

    @org.springframework.web.bind.annotation.GetMapping("/")
    public String health() {
        return "OK";
    }
}

