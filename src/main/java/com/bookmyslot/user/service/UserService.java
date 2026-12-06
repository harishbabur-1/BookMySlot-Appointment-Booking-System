package com.bookmyslot.user.service;

import com.bookmyslot.user.dto.RegisterRequest;
import com.bookmyslot.user.dto.RegisterResponse;

public interface UserService {

    RegisterResponse register(RegisterRequest request);
}