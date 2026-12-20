package com.sa.elecciones.users.application.api;

import com.sa.elecciones.shared.errors.ConflictException;

public class UserNotFoundException extends ConflictException {
    public UserNotFoundException(String userId) {
        super("User not found with ID: " + userId);
    }
    
}
