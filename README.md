# Biblioteca Digital

Base de um sistema de organização de uma biblioteca digital por coleções,
categorias e subcategorias, com materiais digitais associados à classificação.

> O cadastro da estrutura principal está implementado. Busca, edição, remoção,
> menu interativo e demais operações do enunciado permanecem para etapas futuras.

## Arquitetura

O projeto está organizado em camadas para separar as responsabilidades:

- `app`: inicialização da aplicação.
- `presentation`: futura interação com o usuário e menu de operações.
- `application`: coordenação dos casos de uso, incluindo o cadastro.
- `domain`: árvore da biblioteca, entidades e regras de associação.
- `infrastructure`: futuras implementações de suporte, como persistência.

A estrutura do domínio é uma árvore de nós:

```text
Biblioteca Digital
└── Coleção
    └── Categoria
        ├── Subcategoria
        │   └── Material digital
        └── Material digital
```

Uma coleção pode conter categorias. Categorias podem conter outras categorias
(subcategorias) e materiais digitais, sem limitar a profundidade da árvore.
Cada nó mantém sua referência ao pai e uma lista somente para leitura dos
filhos. Materiais digitais são folhas e guardam título, autor e tipo (`LIVRO`,
`ARTIGO`, `VIDEO` ou `OUTRO`).

## Cadastro disponível

A classe `BibliotecaCadastroService` oferece os métodos para:

- criar uma coleção na biblioteca;
- criar uma categoria em uma coleção;
- criar uma subcategoria em outra categoria;
- cadastrar um material digital em uma categoria ou subcategoria.

Exemplo de uso:

```java
BibliotecaCadastroService cadastro = new BibliotecaCadastroService();
Colecao tecnologia = cadastro.criarColecao("Tecnologia");
Categoria computacao = cadastro.criarCategoria(tecnologia, "Computação");
Categoria programacao = cadastro.criarSubcategoria(computacao, "Programação");
cadastro.cadastrarMaterial(
        programacao, "Java para iniciantes", "Maria Souza", TipoMaterial.LIVRO);
```

As operações validam os dados obrigatórios e o tipo de associação permitido,
mantendo automaticamente as referências entre pai e filho. As demais
funcionalidades do enunciado — como busca, edição, remoção, contagem, exibição
de caminhos e menu interativo — ainda não estão implementadas.

## Tecnologias

- Java 17
- Maven

## Estrutura do projeto

```text
.
├── pom.xml
├── README.md
└── src
    ├── main
    │   └── java
    │       └── br/com/bibliotecadigital
    │           ├── app
    │           ├── application
    │               │   └── BibliotecaCadastroService.java
    ├── domain
    │   ├── Biblioteca.java
    │   ├── Categoria.java
    │   ├── Colecao.java
    │   ├── ElementoBiblioteca.java
    │   ├── MaterialDigital.java
    │   └── TipoMaterial.java
    │           ├── infrastructure
    │           └── presentation
    └── test
        └── java
            └── br/com/bibliotecadigital
```

## Como compilar

É necessário ter um JDK 17 ou superior e o Maven instalados.

```bash
mvn compile
```

Para executar os testes:

```bash
mvn test
```
