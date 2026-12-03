package com.example.crudbiblio.util;

public class GenerarHash {
    public static void main(String[] args) {
        String hash = Seguridad.encriptarContrasena("admin123");
        System.out.println("Hash de la contraseña:");
        System.out.println(hash);
    }
}