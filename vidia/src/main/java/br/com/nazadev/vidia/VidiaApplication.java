package br.com.nazadev.vidia;

import br.com.nazadev.vidia.model.DadosSerie;
import br.com.nazadev.vidia.services.ConversorDados;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import br.com.nazadev.vidia.services.ConsumoAPI;

@SpringBootApplication
public class VidiaApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(VidiaApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		var consumoApi = new ConsumoAPI();
		var json = consumoApi.obterDados("https://www.omdbapi.com/?i=tt0903747&apikey=7859898b");

		System.out.println(json);

		ConversorDados conversor = new ConversorDados();

		DadosSerie dados = conversor.obterDados(json, DadosSerie.class);

		System.out.println(dados);

	}
}
