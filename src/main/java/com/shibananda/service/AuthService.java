package com.shibananda.service;

import com.shibananda.dto.auth.LoginRequest;
import com.shibananda.dto.auth.LoginResponse;

public interface AuthService {
	LoginResponse login(LoginRequest loginRequest);
}
