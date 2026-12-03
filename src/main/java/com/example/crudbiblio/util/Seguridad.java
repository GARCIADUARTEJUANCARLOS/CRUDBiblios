package com.example.crudbiblio.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Seguridad {
    public static String encriptarContrasena(String contrasena) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(contrasena.getBytes());
            StringBuilder resultado = new StringBuilder();
            for (byte b : hash) {
                String hexadecimal = Integer.toHexString(0xff & b);
                if (hexadecimal.length() == 1) {
                    resultado.append('0');
                }
                resultado.append(hexadecimal);
            }
            return resultado.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al proteger la contraseña", e);
        }
    }
}

