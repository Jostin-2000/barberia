package com.barberia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * PUNTO DE ARRANQUE de toda la aplicación (el botón ▶ de IntelliJ ejecuta este main).
 *
 * @SpringBootApplication junta tres cosas en una:
 *  1. @Configuration        -> esta clase puede definir configuración.
 *  2. @EnableAutoConfiguration -> Spring configura solo lo que encuentra en el pom
 *                              (servidor web, conexión a PostgreSQL, JPA...).
 *  3. @ComponentScan        -> busca clases con @Service, @Repository, @RestController,
 *                              @Component... en ESTE paquete (com.barberia) y sus subpaquetes,
 *                              y crea un objeto de cada una (un "bean").
 *
 * Por eso todas las demás clases deben estar dentro de com.barberia.
 */
@SpringBootApplication
public class BarberiaApplication {

    public static void main(String[] args) {
        // Enciende Spring: crea los beans, conecta la base de datos y levanta el servidor web
        SpringApplication.run(BarberiaApplication.class, args);
    }
}
