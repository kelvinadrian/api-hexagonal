# Hexagonal API

API REST completa usando Java 21 + Spring Boot com Arquitetura Hexagonal (Ports & Adapters).

## 🏗️ Arquitetura

- **Domain**: Modelos de domínio e exceções
- **Application**: Services e Ports (interfaces)
- **Adapters**: 
  - **In/Web**: Controllers, DTOs, Exception Handlers
  - **Out/Persistence**: Entities, Repositories, Adapters, Mappers

## 🚀 Como Executar

### Pré-requisitos

- Java 21
- Maven 3.9+
- Docker e Docker Compose (para bancos de dados)

### H2 (Memória - Local)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Acesse: http://localhost:8080

### PostgreSQL (Docker)

1. Copie `.env.example` para `.env`:
```bash
cp .env.example .env
```

2. Execute com profile postgres:
```bash
docker compose --profile postgres up --build
```

### SQL Server (Docker)

1. Configure `.env`:
```env
SPRING_PROFILES_ACTIVE=sqlserver
DB_HOST=sqlserver
DB_PORT=1433
DB_NAME=hexagonal_db
DB_USER=sa
DB_PASSWORD=YourStrong@Passw0rd
```

2. Execute:
```bash
docker compose --profile sqlserver up --build
```

### Oracle (Docker)

1. Configure `.env`:
```env
SPRING_PROFILES_ACTIVE=oracle
DB_HOST=oracle
DB_PORT=1521
DB_SERVICE=XE
DB_USER=system
DB_PASSWORD=oracle
```

2. Execute:
```bash
docker compose --profile oracle up --build
```

## 📡 Endpoints

### Usuários

- `POST   /api/v1/users` - Criar usuário
- `GET    /api/v1/users/{id}` - Buscar por ID
- `GET    /api/v1/users?page=0&size=10` - Listar com paginação
- `PUT    /api/v1/users/{id}` - Atualizar usuário
- `DELETE /api/v1/users/{id}` - Deletar usuário

### Produtos

- `POST   /api/v1/products` - Criar produto
- `GET    /api/v1/products/{id}` - Buscar por ID
- `GET    /api/v1/products?page=0&size=10` - Listar com paginação
- `PUT    /api/v1/products/{id}` - Atualizar produto
- `DELETE /api/v1/products/{id}` - Deletar produto

## 📝 Exemplos de Requisições

### Criar Usuário

```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João Silva",
    "email": "joao@example.com"
  }'
```

### Criar Produto

```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Notebook",
    "sku": "NB-001",
    "preco": 2999.99
  }'
```

### Listar Usuários

```bash
curl http://localhost:8080/api/v1/users?page=0&size=10
```

### Atualizar Produto

```bash
curl -X PUT http://localhost:8080/api/v1/products/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Notebook Atualizado",
    "sku": "NB-001",
    "preco": 2799.99
  }'
```

### Deletar Usuário

```bash
curl -X DELETE http://localhost:8080/api/v1/users/{id}
```

## 🔧 Trocar Profile

Edite o arquivo `.env` e altere `SPRING_PROFILES_ACTIVE`:

- `h2` - H2 em memória
- `postgres` - PostgreSQL
- `sqlserver` - SQL Server
- `oracle` - Oracle

Reinicie a aplicação.

## 🛠️ Tecnologias

- Java 21
- Spring Boot 3.2.0
- Spring Data JPA
- Flyway
- Maven
- Docker & Docker Compose

## 📋 Estrutura do Projeto

```
src/main/java/com/example/hexagonalapi/
├── domain/
│   ├── model/
│   └── exception/
├── application/
│   ├── service/
│   └── port/out/
├── adapters/
│   ├── in/web/
│   └── out/persistence/
└── config/
```

## 🧪 Testes

```bash
mvn test
```

## 📦 Build

```bash
mvn clean package
```

## 🐳 Docker

Build da imagem:
```bash
docker build -t hexagonal-api .
```

Execute:
```bash
docker run -p 8080:8080 hexagonal-api
```

