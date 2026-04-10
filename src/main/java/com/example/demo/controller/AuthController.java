package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins="http://localhost:5173")
public class AuthController {

    private final UserRepository repo;

    public AuthController(UserRepository repo) {
        this.repo = repo;
    }

    // SIGNUP
    @PostMapping("/signup")
    public Object signup(@RequestBody User user) {

        // check if email already exists
        User existingUser =
            repo.findByEmail(user.getEmail());

        if (existingUser != null) {

            return "Email already registered";

        }

        user.setRole(
            user.getRole().toLowerCase()
        );

        return repo.save(user);
    }

    // LOGIN
    @PostMapping("/login")
    public User login(@RequestBody User user) {

        User existingUser =
            repo.findByEmailAndPasswordAndRole(
                user.getEmail(),
                user.getPassword(),
                user.getRole().toLowerCase()
            );

        if (existingUser != null) {
            return existingUser;
        }

        return null;
    }

    // VIEW USERS (NEW)
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return repo.findAll();
    }
}