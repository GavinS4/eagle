package com.eaglebank.service;

import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.api.Mapper;
import com.eaglebank.domain.User;
import com.eaglebank.repo.AccountRepo;
import com.eaglebank.repo.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class UserService {
    private final UserRepo userRepo;
    private final AccountRepo accountRepo;
    private final IdGen idGen;
    private final AuthService authService;

    public UserService(UserRepo userRepo, AccountRepo accountRepo, IdGen idGen, AuthService authService) {
        this.userRepo = userRepo;
        this.accountRepo = accountRepo;
        this.idGen = idGen;
        this.authService = authService;
    }

    @Transactional
    public UserResponse create(CreateUserRequest req){
        if (userRepo.existsByEmail(req.email)) {
            throw new IllegalArgumentException("Email already in use");
        }
        User u = new User();
        u.setId(idGen.userId());
        u.setName(req.name);
        u.setAddress(Mapper.toAddress(req.address));
        u.setPhoneNumber(req.phoneNumber);
        u.setEmail(req.email);
        u.setPasswordHash(authService.encode(req.password));
        u.setCreatedTimestamp(OffsetDateTime.now());
        u.setUpdatedTimestamp(u.getCreatedTimestamp());
        userRepo.save(u);
        return Mapper.toUserResponse(u);
    }

    @Transactional(readOnly = true)
    public User requireOwned(String authUserId, String userId){
        if (!authUserId.equals(userId)) {
            throw new SecurityException("Forbidden");
        }
        return userRepo.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public UserResponse fetch(String authUserId, String userId){
        return Mapper.toUserResponse(requireOwned(authUserId, userId));
    }

    @Transactional
    public UserResponse update(String authUserId, String userId, UpdateUserRequest req){
        User u = requireOwned(authUserId, userId);
        if (req.name != null) u.setName(req.name);
        if (req.address != null) u.setAddress(Mapper.toAddress(req.address));
        if (req.phoneNumber != null) u.setPhoneNumber(req.phoneNumber);
        if (req.email != null) u.setEmail(req.email);
        if (req.password != null) u.setPasswordHash(authService.encode(req.password));
        u.setUpdatedTimestamp(OffsetDateTime.now());
        return Mapper.toUserResponse(u);
    }

    @Transactional
    public void delete(String authUserId, String userId){
        User u = requireOwned(authUserId, userId);
        if (accountRepo.existsByUser(u)) {
            throw new ConflictException("A user cannot be deleted when they are associated with a bank account");
        }
        userRepo.delete(u);
    }

    public static class NotFoundException extends RuntimeException { public NotFoundException(String m){super(m);}}
    public static class ConflictException extends RuntimeException { public ConflictException(String m){super(m);}}
}
