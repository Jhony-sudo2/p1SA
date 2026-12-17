package com.sa.elecciones.users.application.exception;

import com.sa.elecciones.shared.errors.ConflictException;

public class CuiAlreadyExistsException extends ConflictException {
    public CuiAlreadyExistsException(String cui) {
        super("CUI already exists: " + cui);
    }
    
}
