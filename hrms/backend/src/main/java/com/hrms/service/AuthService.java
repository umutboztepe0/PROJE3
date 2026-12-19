package com.hrms.service;

import com.hrms.dto.LoginRequest;
import com.hrms.dto.LoginResponse;
import com.hrms.dto.UserInfoResponse;
import com.hrms.entity.UserAccount;
import com.hrms.repository.UserRepository;
import com.hrms.security.CurrentUser;
import com.hrms.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final CurrentUser currentUser;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtService jwtService,
                       CurrentUser currentUser) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserAccount user = userRepository.findByUsername(request.username()).orElseThrow();
        String token = jwtService.generate(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, UserInfoResponse.of(user));
    }

    @Transactional(readOnly = true)
    public UserInfoResponse me() {
        return UserInfoResponse.of(currentUser.get());
    }
}
