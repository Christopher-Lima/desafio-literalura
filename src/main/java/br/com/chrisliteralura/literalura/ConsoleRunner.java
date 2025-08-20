package br.com.chrisliteralura.literalura;

import br.com.chrisliteralura.literalura.model.Autor;
import br.com.chrisliteralura.literalura.model.Livro;
import br.com.chrisliteralura.literalura.service.CatalogoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

@Component
public class ConsoleRunner implements CommandLineRunner {

    private final CatalogoService service;

    public ConsoleRunner(CatalogoService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== LiterALura ===");
            System.out.println("1) Buscar livro pelo título (API Gutendex) e salvar");
            System.out.println("2) Listar livros registrados");
            System.out.println("3) Listar autores");
            System.out.println("4) Listar autores vivos em determinado ano");
            System.out.println("5) Listar livros por idioma (EN, ES, FR, PT)");
            System.out.println("0) Sair");
            System.out.print("> ");

            String op = in.nextLine().trim();
            switch (op) {
                case "1" -> {
                    System.out.print("Título a buscar: ");
                    String titulo = in.nextLine().trim();
                    service.buscarESalvarPorTitulo(titulo).ifPresentOrElse(l -> {
                        System.out.println("\n[Salvo/Atualizado]");
                        imprimirLivro(l);
                    }, () -> System.out.println("Nenhum resultado para esse título na Gutendex."));
                }
                case "2" -> {
                    List<Livro> livros = service.listarLivros();
                    if (livros.isEmpty()) {
                        System.out.println("Nenhum livro cadastrado.");
                    } else {
                        livros.forEach(this::imprimirLivro);
                    }
                }
                case "3" -> {
                    List<Autor> autores = service.listarAutores();
                    if (autores.isEmpty()) {
                        System.out.println("Nenhum autor cadastrado.");
                    } else {
                        for (Autor a : autores) imprimirAutor(a);
                    }
                }
                case "4" -> {
                    System.out.print("Ano (ex.: 1800): ");
                    try {
                        int ano = Integer.parseInt(in.nextLine().trim());
                        List<Autor> autores = service.autoresVivosNoAno(ano);
                        if (autores.isEmpty()) {
                            System.out.println("Nenhum autor vivo em " + ano + " encontrado.");
                        } else {
                            for (Autor a : autores) imprimirAutor(a);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Ano inválido.");
                    }
                }
                case "5" -> {
                    System.out.print("Idioma (EN, ES, FR, PT): ");
                    String idioma = in.nextLine().trim().toUpperCase(Locale.ROOT);
                    List<Livro> livros = service.livrosPorIdioma(idioma);
                    if (livros.isEmpty()) {
                        System.out.println("Nenhum livro com idioma " + idioma + ".");
                    } else {
                        livros.forEach(this::imprimirLivro);
                    }
                }
                case "0" -> {
                    System.out.println("Encerrando. Até mais!");
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void imprimirLivro(Livro l) {
        String autor = l.getAutor() != null ? l.getAutor().getNome() : "(Autor desconhecido)";
        System.out.printf("""
                --------------------------
                Título  : %s
                Autor   : %s
                Idioma  : %s
                Downloads: %s
                """, l.getTitulo(), autor, l.getIdioma(), l.getDownloads());
    }

    private void imprimirAutor(Autor a) {
        System.out.printf("""
                --------------------------
                Autor   : %s
                Nasc.   : %s
                Falec.  : %s
                Livros  : %d
                """, a.getNome(),
                a.getAnoNascimento() == null ? "-" : a.getAnoNascimento(),
                a.getAnoFalecimento() == null ? "-" : a.getAnoFalecimento(),
                a.getLivros() == null ? 0 : a.getLivros().size());
    }
}
