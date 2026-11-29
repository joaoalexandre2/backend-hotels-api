# Backend Hotels API

API REST em Spring Boot para cadastro e consulta de hotéis e quartos, com upload de imagens para o Cloudinary.

> **Estado atual:** o projeto **ainda não compila**. A autenticação está em migração (de JWT para sessão HTTP) e o código de login referencia classes que não existem mais. Veja [Problemas conhecidos](#problemas-conhecidos). Este README descreve o que está implementado e o que falta corrigir.

## Tecnologias

- Java 17 e Spring Boot 3.2.5 (`spring-boot-starter-web`, `spring-boot-starter-validation`)
- Spring Data JPA e Hibernate, com PostgreSQL
- Cloudinary SDK (`cloudinary-http44`) para upload de imagens
- springdoc-openapi (dependência presente no `pom.xml`)
- Maven (com wrapper `mvnw`) e Dockerfile multi-stage

## Arquitetura

Organização em camadas, por pacote em `src/main/java/com/example/Backend_hotels`:

| Pacote | Responsabilidade |
|---|---|
| `controller` | Endpoints REST (`HotelController`, `RoomController`, `AuthController`) |
| `service` | Regras de negócio e conversão entre entidades e DTOs (`HotelService`, `RoomService`, `ImageService`) |
| `repository` | Acesso a dados com Spring Data JPA (`HotelRepository`, `RoomRepository`, `RoomImageRepository`) |
| `domain` | Entidades JPA: `Hotel`, `HotelImage`, `Room`, `RoomImage`, `Rating` |
| `dto` | Objetos de entrada e saída com validação (`HotelRequestDTO`, `RoomRequestDTO`, etc.) |
| `exception` | `GlobalExceptionHandler` centraliza as respostas de erro |
| `config` | Bean do Cloudinary (`CloudinaryConfig`) |

As entidades não são expostas diretamente: a API trabalha com DTOs.

## Endpoints

### Hotéis: `/api/v1/hotels`

| Método | Caminho | Descrição |
|---|---|---|
| `POST` | `/` | Cria um hotel |
| `GET` | `/` | Lista hotéis paginados (padrão: 5 por página). Filtro opcional `?city=` |
| `GET` | `/{hotelId}` | Busca um hotel por ID |
| `PUT` | `/{hotelId}` | Atualiza um hotel |
| `DELETE` | `/{hotelId}` | Remove um hotel |
| `POST` | `/{hotelId}/images` | Envia uma imagem (multipart, campo `file`) e associa ao hotel |
| `DELETE` | `/{hotelId}/images` | Remove uma imagem do hotel. Corpo: `{"url": "..."}` |

### Quartos: `/api/v1/rooms`

| Método | Caminho | Descrição |
|---|---|---|
| `POST` | `/` | Cria um quarto |
| `GET` | `/{id}` | Busca um quarto por ID |
| `GET` | `/hotel/{hotelId}` | Lista os quartos de um hotel |
| `PUT` | `/{id}` | Atualiza um quarto |
| `DELETE` | `/{id}` | Remove um quarto |
| `POST` | `/{id}/images` | Envia uma imagem e associa ao quarto |

### Erros

`GlobalExceptionHandler` trata:
- `ResourceNotFoundException`: recurso inexistente
- `MethodArgumentNotValidException`: falha de validação dos DTOs
- `ImageUploadException`: falha no envio ao Cloudinary

## Modelo de dados

- **Hotel:** nome, cidade, endereço, descrição, descrição da home, imagem principal, preço por noite, avaliação (`Rating`: nota, número de avaliações e rótulo), lista de imagens, lista de comodidades e lista de quartos.
- **Room:** número, tipo, camas, capacidade, preço, disponibilidade, hotel ao qual pertence e lista de imagens.

O esquema do banco é gerado pelo Hibernate com `spring.jpa.hibernate.ddl-auto=update`.

## Configuração

Variáveis de ambiente lidas por `src/main/resources/application.properties`. Veja também [`.env.example`](.env.example).

| Variável | Obrigatória | Padrão | Uso |
|---|---|---|---|
| `DB_URL` | não | `jdbc:postgresql://localhost:5432/hotels_db?sslmode=disable` | URL JDBC do PostgreSQL |
| `DB_USER` | não | `postgres` | Usuário do banco |
| `DB_PASSWORD` | sim | — | Senha do banco |
| `PORT` | não | `8080` | Porta HTTP |
| `CLOUDINARY_CLOUD_NAME` | sim, para upload | — | Nome da conta Cloudinary |
| `CLOUDINARY_API_KEY` | sim, para upload | — | Chave da API Cloudinary |
| `CLOUDINARY_API_SECRET` | sim, para upload | — | Segredo da API Cloudinary |

## Execução local

Pré-requisitos: JDK 17, PostgreSQL em execução e as variáveis acima.

```powershell
$env:DB_PASSWORD = "sua-senha"
./mvnw spring-boot:run
```

Testes:

```powershell
./mvnw test
```

Imagem Docker (o build pula os testes):

```powershell
docker build -t backend-hotels-api .
```

> Enquanto os problemas de compilação abaixo não forem corrigidos, esses comandos falham.

## Testes

Há apenas `BackendHotelsApplicationTests`, que carrega o contexto Spring (`contextLoads`) e, por isso, depende de um banco PostgreSQL disponível. Não há testes de serviço, de controller ou de regras de negócio.

## Problemas conhecidos

Verificados com `./mvnw compile` no estado atual da branch `main`:

1. **Não compila.** `AuthController` usa `JwtService`, que não existe mais no projeto; `LoginRequest` não está importado (está em `dto.hotel`).
2. **Dependência ausente.** `SecurityConfig` usa Spring Security, mas o `pom.xml` não declara `spring-boot-starter-security`.
3. **Credencial fixa no código.** O login aceita um usuário e senha escritos no próprio `AuthController`, como exemplo provisório.
4. **Credenciais versionadas no histórico.** As credenciais do Cloudinary estavam em `application.properties` em commits anteriores. Elas foram removidas do arquivo, mas **precisam ser rotacionadas** no painel do Cloudinary, porque continuam no histórico do Git.
5. **CORS aberto.** `HotelController` usa `@CrossOrigin(origins = "*")`.
6. **Configuração de desenvolvimento em produção.** `spring.jpa.show-sql=true` e `ddl-auto=update` não são adequados para produção.

O que falta para a autenticação funcionar, conforme o histórico de commits: remover as referências ao JWT, declarar o Spring Security, implementar o login por sessão (`/auth/login`, `/auth/me`, `/auth/logout`) com usuários persistidos, e configurar o CORS com a origem do frontend.

## Relação com o admin-hotes

O painel [admin-hotes](https://github.com/joaoalexandre2/admin-hotes) consome esta API e espera o login por sessão com cookie, descrito acima. Enquanto a autenticação não estiver concluída, o painel não consegue autenticar contra este backend.
