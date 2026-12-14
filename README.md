# Biblioteca Digital

Base de um sistema de organização de uma biblioteca digital por coleções,
categorias e subcategorias, com materiais digitais associados à classificação.

> Este repositório contém apenas a estrutura inicial do projeto. As entidades,
> operações e regras do sistema ainda não foram implementadas.

## Arquitetura

O projeto está organizado em camadas para separar as responsabilidades:

- `app`: inicialização da aplicação.
- `presentation`: futura interação com o usuário e menu de operações.
- `application`: futura coordenação dos casos de uso.
- `domain`: futuro modelo de domínio e regras da biblioteca.
- `infrastructure`: futuras implementações de suporte, como persistência.

A estrutura conceitual do domínio é uma árvore: uma coleção pode conter
categorias, uma categoria pode conter subcategorias e materiais, e cada nó pode
ser relacionado ao seu nó pai. O modelo deverá permitir navegar pelos filhos e
ancestrais sem limitar a árvore a uma quantidade fixa de níveis. Os materiais
digitais são associados à classificação e terão atributos como título, autor e
tipo.

As funcionalidades previstas no enunciado incluem cadastro e edição, remoção
de nós com seus descendentes, associação de itens, busca, exibição de caminhos,
contagens e visualização da árvore. Elas serão implementadas em etapas
posteriores, respeitando a separação entre apresentação, casos de uso e domínio.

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

## Estado atual

Somente a estrutura Maven e os pacotes da arquitetura foram preparados. A
aplicação ainda não possui funcionalidades implementadas.
