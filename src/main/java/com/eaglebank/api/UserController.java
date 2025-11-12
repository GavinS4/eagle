package com.eaglebank.api;

import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateUserRequest req){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(req));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<?> fetch(Authentication auth, @PathVariable String userId){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.ok(userService.fetch(subject, userId));
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<?> update(Authentication auth, @PathVariable String userId, @Valid @RequestBody UpdateUserRequest req){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.ok(userService.update(subject, userId, req));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> delete(Authentication auth, @PathVariable String userId){
        String subject = (String) auth.getPrincipal();
        userService.delete(subject, userId);
        return ResponseEntity.noContent().build();
    }
}
