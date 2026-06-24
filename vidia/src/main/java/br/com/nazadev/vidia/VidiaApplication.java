package br.com.nazadev.vidia;

import br.com.nazadev.vidia.principal.Principal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VidiaApplication implements CommandLineRunner {
	public static void main(String[] args) {
		SpringApplication.run(VidiaApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		Principal principal = new Principal();
		principal.exibirMenu();
	}
}
