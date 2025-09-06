package com.authservice.controller;


import com.authservice.dto.APIResponse;
import com.authservice.dto.ChangePasswordDto;
import com.authservice.dto.LoginDto;
import com.authservice.dto.UserDto;
import com.authservice.entity.User;
import com.authservice.repository.UserRepository;
import com.authservice.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  private AuthService authService;

  private UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

          //     http://localhost:8084/api/v1/auth/register
    @PostMapping("/register")
    public ResponseEntity<APIResponse<String>> register(@RequestBody UserDto userDto){
        APIResponse<String> response = authService.register(userDto);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
    }
            //     http://localhost:8084/api/v1/auth/login

    @PostMapping("/login")
    public ResponseEntity<APIResponse<String>> login(@RequestBody LoginDto loginDto){
        APIResponse<String> response = authService.login(loginDto);

        return new ResponseEntity<>(response, HttpStatus.valueOf(response.getStatus()));
    }




          //   http://localhost:8084/api/v1/auth/change-password?username=rakesh123

    @PutMapping("/change-password")
    public ResponseEntity<APIResponse<String>> changePassword(
            @RequestParam String username,
            @RequestBody ChangePasswordDto changePasswordDto
    ) {
        APIResponse<String> response = authService.changePassword(username, changePasswordDto);
        return new ResponseEntity<>(response, HttpStatus.valueOf(response.getStatus()));
    }



    @GetMapping("/get-user")
    public User getUserByUserName(@RequestParam String username){
        User user = userRepository.findByUsername(username);
        return user;
    }
}
