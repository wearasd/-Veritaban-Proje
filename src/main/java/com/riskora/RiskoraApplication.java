package com.riskora;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Locale;

@SpringBootApplication
public class RiskoraApplication {
    static {
        // Tribuo'nun protobuf yansıma kodu Türkçe büyük İ dönüşümünden etkilenmemelidir.
        Locale.setDefault(Locale.ROOT);
    }

    public static void main(String[] args) {
        SpringApplication.run(RiskoraApplication.class, args);
    }
}
