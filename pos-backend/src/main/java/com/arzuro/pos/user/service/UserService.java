package com.arzuro.pos.user.service;

import com.arzuro.pos.user.dto.UpdateMyProfileRequest;
import com.arzuro.pos.user.dto.UserProfileResponse;
import com.arzuro.pos.user.dto.UserRequest;
import com.arzuro.pos.user.dto.UserResponse;
import com.arzuro.pos.user.entity.User;
import com.arzuro.pos.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

//  User Registration
    public UserResponse create(UserRequest request){

//       Check Email
        if(userRepository.existsByEmail(request.email())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User with this email: "+ request.email()+" already exists "
            );
        }
//        Check Phone Number
        if(userRepository.existsByPhoneNumber(request.phoneNumber())){
            throw   new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User with this  phone number already exists"
            );
        }

        User user = new User();
        applyRequest(user,request);
        return toResponse(userRepository.save(user));
    }
//  Get All User

    public List<UserResponse> getAllUser(){
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

//  Get User By Id
    public UserResponse getUserById(Integer id){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "User not found with id :"
                        ));
        return toResponse(user);
    }
//  Update User
    public UserResponse update(UserRequest request, Integer id){
        User user= userRepository.findById(id)
                .orElseThrow(()->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User Not Found"
                        ));
        applyRequest(user,request);
        User updatedUser = userRepository.save(user);
        return toResponse(updatedUser);
    }

//  Delete User
    public void delete(Integer id){
        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User Not Found"
                        ));
        userRepository.delete(user);
    }

// get Profile Info
    public UserProfileResponse getCurrentUser(Authentication authentication){
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }
        String username = authentication.getName();
        User user = userRepository.findByUserName(username)
                .orElseThrow(()->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Current User not found"
                        ));
        return new UserProfileResponse(
                user.getId(),
                user.getUserName(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getPhoneNumber()
        );
    }
//    Update Profile info
public UserProfileResponse updateCurrentUser(
        Authentication authentication,
        UpdateMyProfileRequest request) {

    String username = authentication.getName();

    User user = userRepository.findByUserName(username)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Current user not found"));

    String email = request.email().trim().toLowerCase(Locale.ROOT);

    if (userRepository.existsByEmail(email)
            && !user.getEmail().equalsIgnoreCase(email)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Email is already in use");
    }

    if (userRepository.existsByPhoneNumber(request.phoneNumber())
            && !user.getPhoneNumber().equals(request.phoneNumber())) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Phone number is already in use");
    }

    user.setName(request.name().trim());
    user.setEmail(email);
    user.setPhoneNumber(request.phoneNumber().trim());

    userRepository.save(user);

    return new UserProfileResponse(
            user.getId(),
            user.getUserName(),
            user.getName(),
            user.getEmail(),
            user.getRole(),
            user.getPhoneNumber()
    );
}


    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getUserName(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getCreateAt(),
                user.getUpdatedAt()
        );
    }

    private void applyRequest(User user, UserRequest request) {
        user.setName(request.name().trim());
        user.setEmail(request.email().toLowerCase(Locale.ROOT).trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setUserName(request.userName().trim());
        user.setPhoneNumber(request.phoneNumber());
        user.setRole(request.role());
    }

}
