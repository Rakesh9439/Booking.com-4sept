package com.authservice.service.impl;

import com.authservice.dto.APIResponse;
import com.authservice.dto.ChangePasswordDto;
import com.authservice.dto.LoginDto;
import com.authservice.dto.UserDto;
import com.authservice.entity.User;
import com.authservice.repository.UserRepository;
import com.authservice.service.AuthService;
import com.authservice.service.JWTService;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;

    private AuthenticationManager authenticationManager;

    private JWTService jwtService;



    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JWTService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public APIResponse<String> register(UserDto userDto) {



        // Check wether username exists

        if(userRepository.existsByUsername(userDto.getUsername())) {
            APIResponse<String> response = new APIResponse<>();
            response.setMessage("Registration Failed");
            response.setStatus(500);
            response.setData("User with username exists");
            return response;
        }

        // Check whether Email Exits

        if(userRepository.existsByEmail(userDto.getEmail())) {
            APIResponse<String> response = new APIResponse<>();
            response.setMessage("Registration Failed");
            response.setStatus(500);
            response.setData("User with Email Id exists");
            return response;
        }

        // Encode the password before saving that to the database

        String encryptedPassword = passwordEncoder.encode(userDto.getPassword());
        User user = new User();
        BeanUtils.copyProperties(userDto, user);
        user.setPassword(encryptedPassword);
        //  user.setRole("ROLE_USER");
      //  user.setRole("ROLE_ADMIN");
        user.setRole("ROLE_USER");
        User savedUser = userRepository.save(user);
//        if (savedUser==null) {
//            // custom exception


        // Handle if saving fails
        if (savedUser == null) {
            throw new RuntimeException("User registration failed"); // Or use a custom exception
        }




        // finaliy save the user and return response as APIResponse


        APIResponse<String> response = new APIResponse<>();
        response.setMessage("Registration Done");
        response.setStatus(201);
        response.setData("User is registered");

        return response;


    }

    @Override
    public APIResponse<String> login(LoginDto loginDto) {

        APIResponse<String> response  = new APIResponse<>();

         UsernamePasswordAuthenticationToken  token= new UsernamePasswordAuthenticationToken(
              loginDto.getUsername(),
                 loginDto.getPassword()
         );


          try{

                 Authentication authenticate = authenticationManager.authenticate(token);
                 if(authenticate.isAuthenticated()){

                     String jwtToken  = jwtService.generateToken(loginDto.getUsername(),
                             authenticate.getAuthorities().iterator().next().getAuthority());
                      response.setMessage("User Login successfull");
                      response.setStatus(200);
                     // response.setData("User has logged in");
                     response.setData(jwtToken);
                      return response;
              }
          }catch (Exception e){
              e.printStackTrace();
          }

        response.setMessage("Failed");
        response.setStatus(401);
        response.setData("Un-Authorized Access");

        return response;
    }

    @Override
    public APIResponse<String> changePassword(String username, ChangePasswordDto changePasswordDto) {

        APIResponse<String> response = new APIResponse<>();

           User user = userRepository.findByUsername(username);

        if (user == null) {
            //response.setSuccess(false);
            response.setMessage("User not found with username: " + username);
            response.setStatus(404);
            response.setData(null);
            return response;
        }

        // ✅ Verify old password
        if (!passwordEncoder.matches(changePasswordDto.getOldPassword(), user.getPassword())) {
           // response.setSuccess(false);
            response.setMessage("Old password is incorrect!");
            response.setStatus(400);
            response.setData(null);
            return response;
        }


        // ✅ Match confirm password
        if (!changePasswordDto.getNewPassword().equals(changePasswordDto.getConfirmPassword())) {
             //response.setSuccess(false);
            response.setMessage("New password and confirm password do not match!");
            response.setStatus(400);
            response.setData(null);
            return response;
        }

        // ✅ Update password
        user.setPassword(passwordEncoder.encode(changePasswordDto.getNewPassword()));
        userRepository.save(user);

        // ✅ Generate new JWT token after password update
                String newToken = jwtService.generateToken(user.getUsername(), user.getRole());
       // response.setSuccess(true);
        response.setMessage("Password changed successfully!");
        response.setStatus(200);
        response.setData(newToken);
        return response;




    }
}
