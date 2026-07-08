package br.com.nazadev.vidia.principal;

import br.com.nazadev.vidia.model.DadosEpisodio;
import br.com.nazadev.vidia.model.DadosSerie;
import br.com.nazadev.vidia.model.DadosTemporada;
import br.com.nazadev.vidia.model.Episodio;
import br.com.nazadev.vidia.services.ConsumoAPI;
import br.com.nazadev.vidia.services.ConversorDados;

import java.util.*;
import java.util.stream.Collectors;

public class Principal {

    private Scanner leitura = new Scanner(System.in);
    private ConsumoAPI consumo = new ConsumoAPI();
    private ConversorDados conversor = new ConversorDados();

    private final String ENDERECO = "https://www.omdbapi.com/?t=";
    private final String API_KEY = "&apikey=7859898b";

    public void exibirMenu(){
        System.out.println("Digite o nome da série para busca: ");
        var nomeSerie = leitura.nextLine();
        var json = consumo.obterDados(ENDERECO + nomeSerie.replace(" ", "+") + API_KEY);
        DadosSerie dados = conversor.obterDados(json, DadosSerie.class);
        System.out.println(dados);

        List<DadosTemporada> temporadas = new ArrayList<>();

        for(int i = 1; i <= dados.totalTemporadas(); i++){
            json = consumo.obterDados(ENDERECO + nomeSerie.replace(" ", "+") + "&season=" + i + API_KEY);
            DadosTemporada dadosTemporada = conversor.obterDados(json, DadosTemporada.class);

            temporadas.add(dadosTemporada);
        }
        temporadas.forEach(System.out::println);

        temporadas.forEach(t -> t.episodios().forEach(e -> System.out.println(e.titulo())));

        List<DadosEpisodio> dadosEpisodios = temporadas.stream()
                .flatMap(t -> t.episodios().stream())
                .toList();

        System.out.println("\n OS 10 MELHORES AVALIADOS \n");
        dadosEpisodios.stream()
                .filter(e -> !e.avaliacao().equalsIgnoreCase("N/A"))
                .sorted(Comparator.comparing(DadosEpisodio::avaliacao).reversed())
                .limit(10)
                .map(e -> e.titulo().toUpperCase())
                .forEach(System.out::println);

        List<Episodio> listaEpisodios = temporadas.stream()
                .flatMap(t -> t.episodios().stream()
                        .map(d -> new Episodio(t.temporada(), d)))
                .collect(Collectors.toList());

        listaEpisodios.forEach(System.out::println);

//        System.out.println("A partir de que ano você deseja ver os episódios? ");
//        var ano = leitura.nextInt();
//        leitura.nextLine();
//
//        LocalDate dataBusca = LocalDate.of(ano, 1, 1);
//
//        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//
//        listaEpisodios.stream()
//                .filter(e -> e.getDataLancamento() != null && e.getDataLancamento().isAfter(dataBusca))
//                .forEach(e -> System.out.println(
//                    "Temporada: " + e.getTemporada() + "\n" +
//                            "Episodio: " + e.getNumeroEpisodio() + "\n" +
//                            "Data Lançamento: " + e.getDataLancamento().format(formatador)
//                ));
        System.out.println("Digite um trecho do titulo do episodio: ");

        var trechoTitulo = leitura.nextLine();

        Optional<Episodio> episodioBuscado = listaEpisodios.stream()
                .filter(e -> e.getTitulo().toUpperCase().contains(trechoTitulo.toUpperCase()))
                .findFirst();

        if(episodioBuscado.isPresent()){
            System.out.printf("Episodio %s encontrado na temporada %s", episodioBuscado.get().getTitulo(),episodioBuscado.get().getTemporada());
        } else {
            System.out.println("Episodio não encontrado");
        }

        Map<Integer, Double> avaliacoesPorTemporada = listaEpisodios.stream()
                .filter(e -> e.getAvaliacao() > 0.0)
                .collect(Collectors.groupingBy(Episodio::getTemporada,
                        Collectors.averagingDouble(Episodio::getAvaliacao)));

        System.out.println(avaliacoesPorTemporada);

        DoubleSummaryStatistics est = listaEpisodios.stream()
                .filter(e -> e.getAvaliacao() > 0.0)
                .collect(Collectors.summarizingDouble(Episodio::getAvaliacao));
        System.out.printf("Média: %.2f\n" + "Melhor Episódio: %s\n" + "Pior Episódio: %s\n" +
                "Quantidade de Episodios: %s\n", est.getAverage(), est.getMax(), est.getMin(), est.getCount() );
}
}