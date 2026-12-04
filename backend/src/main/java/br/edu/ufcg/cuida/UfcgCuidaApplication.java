package br.edu.ufcg.cuida;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API REST do sistema UFCG Cuida.
 */
@SpringBootApplication
public class UfcgCuidaApplication {

    public static void main(final String[] args) {
        SpringApplication.run(UfcgCuidaApplication.class, args);
    }
}
