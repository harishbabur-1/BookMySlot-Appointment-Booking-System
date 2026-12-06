package com.bookmyslot.user.service;

import com.bookmyslot.user.dto.RegisterRequest;
import com.bookmyslot.user.dto.RegisterResponse;
import com.bookmyslot.user.dto.LoginRequest;
import com.bookmyslot.user.dto.LoginResponse;

public interface UserService {

    RegisterResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}