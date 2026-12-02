package salonflow.backend;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerarPassword {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "SalonFlow2026";

        String passwordCifrada = encoder.encode(password);

        System.out.println(passwordCifrada);
    }
}