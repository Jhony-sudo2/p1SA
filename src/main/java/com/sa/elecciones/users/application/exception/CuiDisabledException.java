package com.sa.elecciones.users.application.exception;

public class CuiDisabledException extends RuntimeException {
    public CuiDisabledException(String cui) {
        super("CUI " + cui + " is disabled");
    }
    
}
