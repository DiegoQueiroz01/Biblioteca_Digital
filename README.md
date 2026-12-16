# Biblioteca Digital

Base de um sistema de organização de uma biblioteca digital por coleções,
categorias e subcategorias, com materiais digitais associados à classificação.

> O projeto inclui cadastro, associação, busca, listagem, contagem, edição,
> remoção, visualização da árvore e uma interface interativa no terminal.

## Arquitetura

O projeto está organizado em camadas para separar as responsabilidades:

- `app`: inicialização da aplicação.
- `presentation`: menu e visualização da árvore no terminal.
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

## Funcionalidades disponíveis

A classe `BibliotecaCadastroService` oferece métodos para:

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
mantendo automaticamente as referências entre pai e filho. O serviço de busca
localiza materiais por título ou autor, ignorando diferenças de caixa e acentos,
e informa o caminho completo. O serviço de listagem percorre a árvore inteira
para listar materiais, contar itens por coleção e localizar categorias vazias.
O serviço de edição renomeia coleções e categorias, altera os dados do material,
associa categorias ou materiais a outra categoria-pai e remove coleções,
categorias ou materiais. A associação valida a hierarquia e impede ciclos; a
remoção de coleções e categorias também desvincula toda a subárvore.

Para iniciar a interface interativa:

```bash
mvn compile
java -cp target/classes br.com.bibliotecadigital.app.App
```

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
    │           │   ├── BibliotecaCadastroService.java
    │           │   ├── BibliotecaEdicaoService.java
    │           │   ├── ListagemContagemService.java
    │           │   └── busca
    │           ├── domain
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
