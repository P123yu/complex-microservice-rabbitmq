package com.basic.other.Other.controller;

import com.basic.other.Other.producer.AProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@CrossOrigin
@RestController
//@RequestMapping("/api/other")
@RequiredArgsConstructor
public class MyController {

    // Matched this to your Security Config permitAll()
    @GetMapping("/public")
    public String getPublic(){
        return "Hello World - This is Public";
    }

    @GetMapping("/admin")
    public String getAdminMessage(){
        return "Hello Admin - You have a valid JWT with the ADMIN role";
    }

    private final AProducer aProducer;

    @GetMapping("/get")
    public void sendMessage() {
        aProducer.sendOrderCreatedEvent("hello");
    }


}