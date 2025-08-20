package br.com.chrisliteralura.literalura.service;

import br.com.chrisliteralura.literalura.dto.GutendexAuthorDTO;
import br.com.chrisliteralura.literalura.dto.GutendexBookDTO;
import br.com.chrisliteralura.literalura.model.Autor;
import br.com.chrisliteralura.literalura.model.Livro;
import br.com.chrisliteralura.literalura.repository.AutorRepository;
import br.com.chrisliteralura.literalura.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class CatalogoService {

    private final GutendexClient gutendex;
    private final AutorRepository autorRepo;
    private final LivroRepository livroRepo;

    public CatalogoService(GutendexClient gutendex, AutorRepository autorRepo, LivroRepository livroRepo) {
        this.gutendex = gutendex;
        this.autorRepo = autorRepo;
        this.livroRepo = livroRepo;
    }

    @Transactional
    public Optional<Livro> buscarESalvarPorTitulo(String titulo) {
        Optional<GutendexBookDTO> opt = gutendex.buscarPrimeiroPorTitulo(titulo);
        if (opt.isEmpty()) return Optional.empty();

        GutendexBookDTO b = opt.get();

        // idioma: pega o 1º, normaliza para UPPER (2-5 chars)
        String idioma = (b.getLanguages() != null && !b.getLanguages().isEmpty())
                ? b.getLanguages().get(0)
                : "XX";
        idioma = idioma == null ? "XX" : idioma.toUpperCase(Locale.ROOT);

        Integer downloads = b.getDownload_count() == null ? 0 : b.getDownload_count();

        // autor: pega o 1º (se houver)
        GutendexAuthorDTO a = (b.getAuthors() != null && !b.getAuthors().isEmpty())
                ? b.getAuthors().get(0)
                : null;

        Autor autor = null;
        if (a != null) {
            String nomeAutor = a.getName();
            Integer nasc = a.getBirth_year();
            Integer falec = a.getDeath_year();

            autor = autorRepo.findByNomeIgnoreCase(nomeAutor)
                    .orElseGet(() -> autorRepo.save(new Autor(nomeAutor, nasc, falec)));
        }

        // evita duplicidade por título (case-insensitive)
        Optional<Livro> existente = livroRepo.findByTituloIgnoreCase(b.getTitle());
        if (existente.isPresent()) {
            // atualiza campos que podem mudar (downloads/idioma/autor)
            Livro l = existente.get();
            l.setIdioma(idioma);
            l.setDownloads(downloads);
            if (autor != null) l.setAutor(autor);
            return Optional.of(l);
        }

        Livro novo = new Livro(b.getTitle(), idioma, downloads);
        if (autor != null) novo.setAutor(autor);
        return Optional.of(livroRepo.save(novo));
    }

    public List<Livro> listarLivros() {
        return livroRepo.findAllWithAutor().stream()
                .sorted(Comparator.comparing(Livro::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Autor> listarAutores() {
        return autorRepo.findAllWithLivros().stream()
                .sorted(Comparator.comparing(Autor::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Autor> autoresVivosNoAno(Integer ano) {
        return autorRepo.autoresVivosNoAnoWithLivros(ano).stream()
                .sorted(Comparator.comparing(Autor::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Livro> livrosPorIdioma(String idioma) {
        return livroRepo.findByIdiomaWithAutor(idioma).stream()
                .sorted(Comparator.comparing(Livro::getTitulo, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
