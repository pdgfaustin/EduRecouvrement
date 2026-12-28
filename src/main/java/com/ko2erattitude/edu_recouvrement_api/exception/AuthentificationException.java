package com.ko2erattitude.edu_recouvrement_api.exception;

public class AuthentificationException extends RuntimeException {

    public AuthentificationException() {
        super("Identifiants invalides.");
    }
}