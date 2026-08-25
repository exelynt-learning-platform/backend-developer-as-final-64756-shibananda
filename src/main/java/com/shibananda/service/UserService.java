package com.shibananda.service;

import com.shibananda.entity.User;

public interface UserService {
	User findByUsername(String username);

	User findById(Long id);
}
