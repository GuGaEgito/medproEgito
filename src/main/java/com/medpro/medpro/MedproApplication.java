package com.medpro.medpro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class MedproApplication {

    public static void main(String[] args) {
        // Horários da clínica são de Brasília, mesmo que o servidor (Render) rode em UTC
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
        SpringApplication.run(MedproApplication.class, args);
    }
}
