package br.com.chrisliteralura.literalura.repository;

import br.com.chrisliteralura.literalura.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {
    Optional<Livro> findByTituloIgnoreCase(String titulo);

    // Lista todos os livros já com autor carregado
    @Query("""
           SELECT l FROM Livro l
           LEFT JOIN FETCH l.autor
           """)
    List<Livro> findAllWithAutor();

    // Lista por idioma já com autor carregado (case-insensitive)
    @Query("""
           SELECT l FROM Livro l
           LEFT JOIN FETCH l.autor
           WHERE UPPER(l.idioma) = UPPER(:idioma)
           """)
    List<Livro> findByIdiomaWithAutor(String idioma);
}
