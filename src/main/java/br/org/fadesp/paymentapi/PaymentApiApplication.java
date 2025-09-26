package br.org.fadesp.paymentapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main class for the Payment API application.
 * This application provides REST endpoints for managing payments from individuals and companies.
 *
 * @author Rodinei Costa
 * @version 1.0.0
 */
@SpringBootApplication
public class PaymentApiApplication {

    /**
     * Main method to start the Spring Boot application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        SpringApplication.run(PaymentApiApplication.class, args);
    }

}