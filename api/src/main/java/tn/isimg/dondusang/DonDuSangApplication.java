package tn.isimg.dondusang;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée du service Web RESTful "ISIMG Don du Sang".
 * Démarre le serveur Tomcat embarqué sur le port 8080.
 */
@SpringBootApplication
public class DonDuSangApplication {

    public static void main(String[] args) {
        SpringApplication.run(DonDuSangApplication.class, args);
    }
}
