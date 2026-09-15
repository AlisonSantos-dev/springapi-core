# springapi-core

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen?logo=springboot)
![Maven](https://img.shields.io/badge/Maven-build-red?logo=apachemaven)
![H2](https://img.shields.io/badge/H2-database%20(test)-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-database%20(prod)-336791?logo=postgresql&logoColor=white)
![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)

API REST de um sistema de pedidos (e-commerce), construída em Java com Spring Boot, Spring Data JPA e Hibernate, seguindo a arquitetura em camadas *resource → service → repository*.

REST API for an order-management (e-commerce) system, built in Java with Spring Boot, Spring Data JPA and Hibernate, following a layered *resource → service → repository* architecture.

> Projeto de estudo desenvolvido a partir do curso **Java COMPLETO** (Dr. Nélio Alves, [devsuperior.com.br](https://devsuperior.com.br)), com base na aula em vídeo: [Web Services com Spring Boot e JPA/Hibernate](https://youtu.be/jIa8R69pKh8).
> Study project developed while following the **Java COMPLETO** course (Dr. Nélio Alves, [devsuperior.com.br](https://devsuperior.com.br)), based on the video lesson: [Web Services with Spring Boot and JPA/Hibernate](https://youtu.be/jIa8R69pKh8).

---

## Índice / Table of contents

- [🇧🇷 Português](#-português)
  - [Sobre o projeto](#sobre-o-projeto)
  - [Modelo de domínio](#modelo-de-domínio)
  - [Arquitetura](#arquitetura)
  - [Tecnologias](#tecnologias)
  - [Endpoints da API](#endpoints-da-api)
  - [Como rodar o projeto](#como-rodar-o-projeto)
  - [Deploy (opcional)](#deploy-opcional)
  - [Estrutura de pastas](#estrutura-de-pastas)
  - [Próximos passos](#próximos-passos)
  - [Autor](#autor)
- [🇺🇸 English](#-english)
  - [About the project](#about-the-project)
  - [Domain model](#domain-model)
  - [Architecture](#architecture)
  - [Tech stack](#tech-stack)
  - [API endpoints](#api-endpoints)
  - [Running locally](#running-locally)
  - [Deploy (optional)](#deploy-optional)
  - [Folder structure](#folder-structure)
  - [Next steps](#next-steps)
  - [Author](#author)

---

## 🇧🇷 Português

### Sobre o projeto

Este projeto simula o backend de uma loja virtual simples, com usuários, produtos, categorias, pedidos, itens de pedido e pagamentos. O foco é praticar:

- Criação de um projeto Spring Boot do zero;
- Modelagem de domínio com JPA/Hibernate (relacionamentos um-para-muitos, muitos-para-muitos com atributos extras e um-para-um);
- Separação em camadas lógicas (resource, service, repository, entities);
- Configuração de banco de dados de teste (H2) e povoamento automático via `CommandLineRunner`;
- CRUD (Create, Retrieve, Update, Delete);
- Tratamento de exceções da API (recurso não encontrado, violação de integridade de dados).

### Modelo de domínio

```mermaid
classDiagram
    class User {
        +Long id
        +String name
        +String email
        +String phone
        +String password
    }
    class Order {
        +Long id
        +Instant moment
        +OrderStatus orderStatus
        +total() double
    }
    class OrderItem {
        +Integer quantity
        +Double price
        +subTotal() double
    }
    class Product {
        +Long id
        +String name
        +String description
        +Double price
        +String imgUrl
    }
    class Category {
        +Long id
        +String name
    }
    class Payment {
        +Long id
        +Instant moment
    }
    class OrderStatus {
        <<enumeration>>
        WAITING_PAYMENT
        PAID
        SHIPPED
        DELIVERED
        CANCELED
    }

    User "1" --> "*" Order : orders
    Order "1" --> "0..1" Payment : payment
    Order "1" --> "*" OrderItem : items
    Product "1" --> "*" OrderItem : items
    Product "*" --> "*" Category : categories
    Order --> OrderStatus
```

Um `Order` pertence a um `User` (cliente), pode ter um `Payment` associado e é composto por vários `OrderItem`, que ligam o pedido aos `Product` comprados (associação muitos-para-muitos com atributos extras: quantidade e preço no momento da compra). Cada `Product` pertence a uma ou mais `Category`.

### Arquitetura

```
Application
     │
     ▼
Resource Layer      (REST controllers)
     │
     ▼
Service Layer        ──────────┐
     │                          │
     ▼                          ▼
Data Access Layer          Entities
(repositories / JPA)
```

- **Resource**: controladores REST (`@RestController`), responsáveis por receber requisições HTTP e devolver respostas;
- **Service**: regras de negócio, chama os repositórios e trata exceções (recurso não encontrado, violação de integridade);
- **Repository**: interfaces `JpaRepository` responsáveis pelo acesso a dados;
- **Entities**: classes de domínio mapeadas com JPA/Hibernate.

### Tecnologias

- Java 21
- Spring Boot 4.1.0
- Spring Web
- Spring Data JPA / Hibernate
- Maven
- H2 Database (perfil de teste)
- PostgreSQL (driver configurado para produção)
- Postman (testes manuais dos endpoints)
- Heroku (opção de deploy)

### Endpoints da API

| Recurso | Método | Rota | Descrição |
|---|---|---|---|
| Users | `GET` | `/users` | Lista todos os usuários |
| Users | `GET` | `/users/{id}` | Busca um usuário por id |
| Users | `POST` | `/users` | Cadastra um novo usuário |
| Users | `PUT` | `/users/{id}` | Atualiza um usuário existente |
| Users | `DELETE` | `/users/{id}` | Remove um usuário |
| Categories | `GET` | `/categories` | Lista todas as categorias |
| Categories | `GET` | `/categories/{id}` | Busca uma categoria por id |
| Products | `GET` | `/products` | Lista todos os produtos |
| Products | `GET` | `/products/{id}` | Busca um produto por id |
| Orders | `GET` | `/orders` | Lista todos os pedidos |
| Orders | `GET` | `/orders/{id}` | Busca um pedido por id |

> No estado atual do projeto, apenas o recurso `User` tem CRUD completo; `Category`, `Product` e `Order` possuem apenas leitura (`GET`). Veja [Próximos passos](#próximos-passos).

A API trata os seguintes erros:

- `404 Not Found` – recurso inexistente (`ResourceNotFoundException`);
- `400 Bad Request` – violação de integridade dos dados, por exemplo, tentar excluir um registro referenciado por outro (`DatabaseException`).

### Como rodar o projeto

Pré-requisitos: JDK 21 e Maven (ou use o wrapper incluso, `mvnw`).

```bash
git clone https://github.com/AlisonSantos-dev/springapi-core.git
cd springapi-core
./mvnw spring-boot:run
```

Por padrão, o projeto sobe com o perfil `test`, usando banco H2 em memória já populado com alguns usuários, categorias, produtos, pedidos e pagamentos (dados de exemplo, sem uso real).

- API disponível em: `http://localhost:8080`
- Console do H2: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Usuário: `sa` — senha: *(em branco)*

Teste os endpoints com o Postman ou `curl`, por exemplo:

```bash
curl http://localhost:8080/users
```

### Deploy (opcional)

O projeto está preparado para deploy no Heroku com PostgreSQL (perfil `prod`), seguindo o material do curso. Essa etapa é opcional e não é necessária para rodar o projeto localmente.

### Estrutura de pastas

```
src/main/java/com/alisonsantos/springapi_core
├── SpringapiCoreApplication.java
├── config/                # configuração do perfil de teste (seed do banco)
├── entities/               # classes de domínio (User, Order, Product, Category, Payment...)
│   ├── enums/              # OrderStatus
│   └── pk/                 # chave composta do OrderItem
├── repositories/           # interfaces JpaRepository
├── resources/              # controllers REST
│   └── exceptions/         # tratamento global de exceções
└── services/               # regras de negócio
    └── exceptions/         # exceções de negócio
```

### Próximos passos

Ideias para evoluir o projeto além do que foi feito no curso:

- Completar o CRUD de `Product`, `Category` e `Order` (hoje só leitura);
- Adicionar testes automatizados (unitários e de integração);
- Adicionar autenticação/autorização (Spring Security + JWT);
- Documentar a API com Swagger/OpenAPI;
- Adicionar paginação nas listagens;
- Publicar uma versão em produção (Heroku, Render ou similar).

### Autor

Desenvolvido por **Alison Santos** durante os estudos de back-end Java.

- GitHub: [@AlisonSantos-dev](https://github.com/AlisonSantos-dev)
- Repositório: [springapi-core](https://github.com/AlisonSantos-dev/springapi-core)

---

## 🇺🇸 English

### About the project

This project simulates the backend of a simple online store, with users, products, categories, orders, order items and payments. The main goal is to practice:

- Creating a Spring Boot project from scratch;
- Domain modeling with JPA/Hibernate (one-to-many, many-to-many with extra attributes, and one-to-one relationships);
- Splitting the application into logical layers (resource, service, repository, entities);
- Setting up a test database (H2) and seeding it automatically with a `CommandLineRunner`;
- CRUD (Create, Retrieve, Update, Delete);
- API exception handling (resource not found, data integrity violations).

### Domain model

```mermaid
classDiagram
    class User {
        +Long id
        +String name
        +String email
        +String phone
        +String password
    }
    class Order {
        +Long id
        +Instant moment
        +OrderStatus orderStatus
        +total() double
    }
    class OrderItem {
        +Integer quantity
        +Double price
        +subTotal() double
    }
    class Product {
        +Long id
        +String name
        +String description
        +Double price
        +String imgUrl
    }
    class Category {
        +Long id
        +String name
    }
    class Payment {
        +Long id
        +Instant moment
    }
    class OrderStatus {
        <<enumeration>>
        WAITING_PAYMENT
        PAID
        SHIPPED
        DELIVERED
        CANCELED
    }

    User "1" --> "*" Order : orders
    Order "1" --> "0..1" Payment : payment
    Order "1" --> "*" OrderItem : items
    Product "1" --> "*" OrderItem : items
    Product "*" --> "*" Category : categories
    Order --> OrderStatus
```

An `Order` belongs to a `User` (the client), may have an associated `Payment`, and is made up of several `OrderItem`s, which link the order to the `Product`s purchased (a many-to-many association with extra attributes: quantity and price at purchase time). Each `Product` belongs to one or more `Category`.

### Architecture

```
Application
     │
     ▼
Resource Layer      (REST controllers)
     │
     ▼
Service Layer        ──────────┐
     │                          │
     ▼                          ▼
Data Access Layer          Entities
(repositories / JPA)
```

- **Resource**: REST controllers (`@RestController`), handle HTTP requests and responses;
- **Service**: business rules, calls repositories and raises/handles exceptions (not found, integrity violation);
- **Repository**: `JpaRepository` interfaces responsible for data access;
- **Entities**: domain classes mapped with JPA/Hibernate.

### Tech stack

- Java 21
- Spring Boot 4.1.0
- Spring Web
- Spring Data JPA / Hibernate
- Maven
- H2 Database (test profile)
- PostgreSQL (driver configured for production)
- Postman (manual endpoint testing)
- Heroku (optional deployment target)

### API endpoints

| Resource | Method | Route | Description |
|---|---|---|---|
| Users | `GET` | `/users` | List all users |
| Users | `GET` | `/users/{id}` | Get a user by id |
| Users | `POST` | `/users` | Create a new user |
| Users | `PUT` | `/users/{id}` | Update an existing user |
| Users | `DELETE` | `/users/{id}` | Delete a user |
| Categories | `GET` | `/categories` | List all categories |
| Categories | `GET` | `/categories/{id}` | Get a category by id |
| Products | `GET` | `/products` | List all products |
| Products | `GET` | `/products/{id}` | Get a product by id |
| Orders | `GET` | `/orders` | List all orders |
| Orders | `GET` | `/orders/{id}` | Get an order by id |

> In the project's current state, only the `User` resource has full CRUD; `Category`, `Product` and `Order` are currently read-only (`GET`). See [Next steps](#next-steps).

The API handles the following errors:

- `404 Not Found` – resource does not exist (`ResourceNotFoundException`);
- `400 Bad Request` – data integrity violation, e.g. trying to delete a record referenced elsewhere (`DatabaseException`).

### Running locally

Requirements: JDK 21 and Maven (or use the included wrapper, `mvnw`).

```bash
git clone https://github.com/AlisonSantos-dev/springapi-core.git
cd springapi-core
./mvnw spring-boot:run
```

By default, the project starts with the `test` profile, using an in-memory H2 database already seeded with sample users, categories, products, orders and payments (demo data only).

- API available at: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa` — password: *(blank)*

Test the endpoints with Postman or `curl`, for example:

```bash
curl http://localhost:8080/users
```

### Deploy (optional)

The project is set up for deployment to Heroku with PostgreSQL (`prod` profile), following the course material. This step is optional and not required to run the project locally.

### Folder structure

```
src/main/java/com/alisonsantos/springapi_core
├── SpringapiCoreApplication.java
├── config/                # test-profile configuration (database seed)
├── entities/               # domain classes (User, Order, Product, Category, Payment...)
│   ├── enums/              # OrderStatus
│   └── pk/                 # OrderItem composite key
├── repositories/           # JpaRepository interfaces
├── resources/              # REST controllers
│   └── exceptions/         # global exception handling
└── services/               # business rules
    └── exceptions/         # business exceptions
```

### Next steps

Ideas to evolve the project beyond the course scope:

- Complete CRUD for `Product`, `Category` and `Order` (currently read-only);
- Add automated tests (unit and integration);
- Add authentication/authorization (Spring Security + JWT);
- Document the API with Swagger/OpenAPI;
- Add pagination to list endpoints;
- Deploy a live version (Heroku, Render, or similar).

### Author

Built by **Alison Santos** while studying Java back-end development.

- GitHub: [@AlisonSantos-dev](https://github.com/AlisonSantos-dev)
- Repository: [springapi-core](https://github.com/AlisonSantos-dev/springapi-core)
