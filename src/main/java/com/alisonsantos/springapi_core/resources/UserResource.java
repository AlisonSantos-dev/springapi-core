package com.alisonsantos.springapi_core.resources;

import com.alisonsantos.springapi_core.entities.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/users")
public class UserResource {

    @GetMapping
    public ResponseEntity<User> findAll(){
        User u = new User(1L, "Alison Souza Santos", "alissonsouza922@gmail.com", "5544998189727", "12345");
        return ResponseEntity.ok().body(u);
    }
}
