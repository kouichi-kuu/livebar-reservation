package com.livebar.reservation.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = "password123";

        String encodedPassword =
                encoder.encode(password);

        System.out.println(encodedPassword);
    }
}