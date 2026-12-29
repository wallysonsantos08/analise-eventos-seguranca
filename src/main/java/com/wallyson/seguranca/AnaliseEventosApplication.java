package com.wallyson.seguranca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação.
 *
 * O @SpringBootApplication liga três coisas de uma vez:
 *  - configuração automática (o Spring decide o básico por você);
 *  - varredura de componentes (ele procura @Service, @RestController, @Repository
 *    no pacote com.wallyson.seguranca e nos subpacotes);
 *  - configuração via classe Java.
 */
@SpringBootApplication
public class AnaliseEventosApplication {

    public static void main(String[] args) {
        SpringApplication.run(AnaliseEventosApplication.class, args);
    }
}
