package com.example.todo.controller;


import com.example.todo.models.User;
import com.example.todo.repository.UserRepository;
import com.example.todo.service.UserService;
import com.example.todo.utils.JWTUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class UserController {
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserService userService;
    @Autowired
    private JWTUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody Map<String, String> body){
        String email = body.get("email");
        String password = body.get("password");
        String hashedPassword = passwordEncoder.encode(password);

        if(userService.getUserByEmail(email).isPresent()){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email Already Exists");
//            return new ResponseEntity<>("User Already Exists", HttpStatus.CONFLICT);
        }
        userService.createUser(User.builder().email(email).password(hashedPassword).build());
        return new ResponseEntity<>("User created successfully", HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> body){
        String email = body.get("email");
        String password = body.get("password");

        Optional<User> curUser = userService.getUserByEmail(email);
        if(curUser.isEmpty()){
            return new ResponseEntity<>(Map.of("message","User not found"), HttpStatus.UNAUTHORIZED);
        }
        User user = curUser.get();
        if(!passwordEncoder.matches(password, user.getPassword())){
            return new ResponseEntity<>(Map.of("message","Email or password doesn't match"), HttpStatus.NOT_FOUND);
        }

        String token = jwtUtil.generateToken(email);

        return new ResponseEntity<>(Map.of("token", token), HttpStatus.OK);
    }
}
