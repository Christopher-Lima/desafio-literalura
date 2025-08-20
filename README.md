# LiterALura (Java 24 + Spring Boot 3.5 + PostgreSQL)

Catálogo de livros com consumo da API Gutendex e persistência no Postgres.

## Requisitos
- Java 24
- Maven 3.9+
- PostgreSQL 14+
- IntelliJ IDEA (recomendado)

## Rodar local
1. Configure o PostgreSQL (DB `literalura`, user `literalura`, senha `literalura123`).
2. Ajuste `src/main/resources/application.properties` se necessário.
3. Rode a app pelo IntelliJ ou: `mvn spring-boot:run`.

## Menu
1. Buscar livro pelo título (Gutendex) e salvar
2. Listar livros
3. Listar autores
4. Autores vivos em determinado ano
5. Livros por idioma (EN, ES, FR, PT)
0. Sair
