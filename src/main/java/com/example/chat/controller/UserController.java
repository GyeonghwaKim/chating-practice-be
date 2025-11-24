package com.example.chat.controller;

import com.example.chat.dto.UserDTO;
import com.example.chat.entity.User;
import com.example.chat.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    /**
     * 회원가입
     */
    @PostMapping("/register")
    public ResponseEntity<UserDTO.Response> register(@RequestBody UserDTO.RegisterRequest request) {
        try {
            User user = userService.registerUser(
                    request.getUsername(),
                    request.getPassword(),
                    request.getNickname()
            );
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(UserDTO.Response.from(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 로그인
     */
    @PostMapping("/login")
    public ResponseEntity<UserDTO.Response> login(@RequestBody UserDTO.LoginRequest request) {
        try {
            User user = userService.login(request.getUsername(), request.getPassword());
            return ResponseEntity.ok(UserDTO.Response.from(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    /**
     * 사용자 조회 (ID)
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO.Response> getUserById(@PathVariable Long userId) {
        try {
            User user = userService.findById(userId);
            return ResponseEntity.ok(UserDTO.Response.from(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 모든 사용자 조회
     */
    @GetMapping
    public ResponseEntity<List<UserDTO.Response>> getAllUsers() {
        List<User> users = userService.findAllUsers();
        List<UserDTO.Response> responses = users.stream()
                .map(UserDTO.Response::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * 사용자 정보 수정
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserDTO.Response> updateUser(
            @PathVariable Long userId,
            @RequestBody UserDTO.UpdateRequest request) {
        try {
            User user = userService.updateUser(userId, request.getNickname());
            return ResponseEntity.ok(UserDTO.Response.from(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 사용자 삭제
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        try {
            userService.deleteUser(userId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
