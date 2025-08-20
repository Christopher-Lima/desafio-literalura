package br.com.chrisliteralura.literalura.repository;

import br.com.chrisliteralura.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    Optional<Autor> findByNomeIgnoreCase(String nome);

    @Query("""
           SELECT a FROM Autor a
           WHERE (a.anoNascimento IS NULL OR a.anoNascimento <= :ano)
             AND (a.anoFalecimento IS NULL OR a.anoFalecimento >= :ano)
           """)
    List<Autor> autoresVivosNoAno(Integer ano);

    // Lista autores já com livros (DISTINCT pra evitar duplicatas por join)
    @Query("""
           SELECT DISTINCT a FROM Autor a
           LEFT JOIN FETCH a.livros
           """)
    List<Autor> findAllWithLivros();

    // Autores vivos em um ano, já com livros
    @Query("""
           SELECT DISTINCT a FROM Autor a
           LEFT JOIN FETCH a.livros
           WHERE (a.anoNascimento IS NULL OR a.anoNascimento <= :ano)
             AND (a.anoFalecimento IS NULL OR a.anoFalecimento >= :ano)
           """)
    List<Autor> autoresVivosNoAnoWithLivros(Integer ano);
}
