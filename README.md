# Plataforma Acadêmica — API Gateway e Microsserviços

Trabalho prático da disciplina **Arquitetura de Software** (PUC Minas).

## Arquitetura

```
Cliente (Postman/Browser)
        │
        ▼
  API Gateway (:8080)  ←── ponto único de entrada
    │           │
    ▼           ▼
Alunos      Cursos
(:8081)     (:8082)
  │           │
  ▼           ▼
 H2 DB       H2 DB
```

## Tecnologias

- **Java 17**
- **Spring Boot 3.2** (microsserviços)
- **Spring Cloud Gateway** (API Gateway)
- **Spring Data JPA + H2** (persistência independente por serviço)
- **Docker Compose** (orquestração)

## Como executar

### Com Docker (recomendado para apresentação)

```bash
docker compose up --build
```

Aguarde os 3 containers subirem. O gateway ficará em `http://localhost:8080`.

### Sem Docker (desenvolvimento local)

Em 3 terminais separados:

```bash
cd servico-alunos && mvn spring-boot:run
cd servico-cursos && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

## Endpoints (via API Gateway)

| Método | URL | Descrição |
|--------|-----|-----------|
| POST | `http://localhost:8080/api/alunos` | Cadastrar aluno |
| GET | `http://localhost:8080/api/alunos` | Listar alunos |
| GET | `http://localhost:8080/api/alunos/{id}` | Buscar aluno |
| POST | `http://localhost:8080/api/cursos` | Cadastrar curso |
| GET | `http://localhost:8080/api/cursos` | Listar cursos |
| GET | `http://localhost:8080/api/cursos/{id}` | Buscar curso |

## Exemplos de requisição

### Cadastrar aluno

```bash
curl -X POST http://localhost:8080/api/alunos \
  -H "Content-Type: application/json" \
  -d "{\"nome\":\"Maria Silva\",\"matricula\":\"2024001\",\"email\":\"maria@email.com\"}"
```

### Cadastrar curso

```bash
curl -X POST http://localhost:8080/api/cursos \
  -H "Content-Type: application/json" \
  -d "{\"nome\":\"Arquitetura de Software\",\"codigo\":\"ARQ001\",\"cargaHoraria\":60}"
```

## Demonstrações obrigatórias

1. **Roteamento** — todas as requisições passam por `:8080/api/...`
2. **Dois microsserviços** — alunos e cursos acessados pelo gateway
3. **Logs** — verifique o terminal do `api-gateway` (filtro `LoggingFilter`)
4. **Tempo de resposta** — header `X-Response-Time` em cada resposta
5. **Acesso direto vs gateway** — compare `localhost:8081/alunos` com `localhost:8080/api/alunos`
6. **Serviço indisponível** — `docker stop servico-cursos` e tente `GET /api/cursos`
7. **Trade-offs** — ver slides em `docs/apresentacao-slides.pdf`

## Estrutura do projeto

```
TrabalhoArquitetura/
├── api-gateway/          # Spring Cloud Gateway
├── servico-alunos/       # Microsserviço de Alunos
├── servico-cursos/       # Microsserviço de Cursos
├── docker-compose.yml
└── docs/
    ├── postman-collection.json
    ├── apresentacao-slides.pptx
    ├── apresentacao-slides.pdf
    └── demo.mp4
```
