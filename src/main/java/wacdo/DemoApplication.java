package wacdo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Point d'entrée : active la configuration automatique de Spring Boot
// et la découverte des composants dans wacdo et ses sous-packages.
@SpringBootApplication
public class DemoApplication {

	// Java commence ici. Spring démarre l'application et le serveur web intégré.
	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

}
