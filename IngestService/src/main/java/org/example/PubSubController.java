package org.example;

@org.springframework.web.bind.annotation.RestController
public class PubSubController {

    @org.springframework.web.bind.annotation.PostMapping("/pubsub/push")
    public org.springframework.http.ResponseEntity<String> receiveMessage(@org.springframework.web.bind.annotation.RequestBody String body) {
        System.out.println("Received Pub/Sub message: " + body);
        return org.springframework.http.ResponseEntity.ok("OK");
    }

}
