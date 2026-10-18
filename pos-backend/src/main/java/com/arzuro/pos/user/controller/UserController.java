package com.arzuro.pos.user.controller;


import com.arzuro.pos.user.dto.UpdateMyProfileRequest;
import com.arzuro.pos.user.dto.UserProfileResponse;
import com.arzuro.pos.user.dto.UserRequest;
import com.arzuro.pos.user.dto.UserResponse;
import com.arzuro.pos.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://localhost:5174"
})
public class UserController {
    private final UserService userService ;
    public UserController(UserService userService){
        this.userService = userService;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse create(
          @Valid @RequestBody UserRequest request){
            return userService.create(request);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> findAll(){
        return userService.getAllUser();
    }
    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(Authentication authentication){
        return userService.getCurrentUser(authentication);
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public UserResponse findById(
            @Valid @PathVariable Integer id
    ){
        return userService.getUserById(id);
    }

    @PatchMapping("/me")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public UserProfileResponse updateCurrentUser(
            Authentication authentication,
            @Valid @RequestBody UpdateMyProfileRequest request) {
        return userService.updateCurrentUser(authentication, request);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse update(
            @Valid @PathVariable Integer id,
            @Valid @RequestBody UserRequest request
    ){
        return userService.update(request,id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void delete(
            @Valid @PathVariable Integer id
    ){
        userService.delete(id);
    }


}
