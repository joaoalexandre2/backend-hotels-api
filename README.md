# 🏨 Backend Hotels API

API REST desenvolvida com **Spring Boot** para gerenciamento de hotéis, quartos e imagens.

O projeto cobre o cadastro e a consulta de hotéis e quartos. Não há fluxo de reservas implementado.

---

# 🚀 Tecnologias utilizadas

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- Maven
- PostgreSQL (H2 nos testes)
- Spring Security (autenticação por sessão com cookie)
- REST API
- DTO Pattern
- Pagination
- Exception Handling

---

# 📂 Arquitetura do Projeto

O projeto segue uma arquitetura em camadas para manter o código organizado e escalável.

---

# 🔐 Autenticação

Login por **sessão HTTP com cookie** (Spring Security, senhas com BCrypt).

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/auth/login` | público | Recebe `{ "username", "password" }` e abre a sessão |
| `GET` | `/auth/me` | público | Retorna o usuário logado, ou `401` |
| `POST` | `/auth/logout` | público | Encerra a sessão |
| `GET` | `/api/v1/**` | **público** | Consulta de hotéis e quartos |
| `POST` `PUT` `PATCH` `DELETE` | `/api/v1/**` | **exige login** | Criar, editar e excluir |

- Requisições que alteram dados precisam do cabeçalho `X-Requested-With` (defesa contra CSRF).
- O frontend deve enviar cookies (`withCredentials: true` no Axios).

# ⚙️ Configuração (variáveis de ambiente)

Nenhum segredo fica no código. Defina no ambiente (ou no painel do Render):

| Variável | Obrigatória | Descrição |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | em produção | Conexão PostgreSQL (o padrão aponta para um banco local) |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | sim | Cria o administrador na primeira execução |
| `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` | sim | Upload de imagens |
| `CORS_ALLOWED_ORIGINS` | em produção | Origens do frontend, separadas por vírgula (padrão `http://localhost:5173`) |
| `SESSION_COOKIE_SECURE` | em produção | `true` com HTTPS |
| `SESSION_COOKIE_SAMESITE` | em produção | `none` se o frontend estiver em outro domínio |

# 🧪 Testes

```bash
./mvnw test
```

Os testes cobrem:

- integração de autenticação (login, logout, rotas públicas e protegidas) com H2 em memória;
- serviços (`HotelService` e `RoomService`), com Mockito, incluindo o retorno 404 para recursos inexistentes;
- controllers (`HotelController` e `RoomController`), com MockMvc isolado do contexto de segurança, cobrindo validação e status HTTP; o `RoomController` também cobre o upload de imagem.

# ⚠️ Limitações conhecidas

- **Sem papéis:** qualquer usuário logado pode criar, editar e excluir hotéis e quartos. O único usuário é criado pelo `AdminInitializer` a partir de `ADMIN_USERNAME` e `ADMIN_PASSWORD`; não há tela ou API para gerenciar usuários.
- **Leitura pública:** `GET /api/v1/**` não exige login, o que inclui todos os hotéis e quartos.
- **Sem migrations:** o esquema é gerado pelo Hibernate com `ddl-auto=update`. Não há Flyway nem Liquibase, então mudanças de esquema não são versionadas.
- **Lista de quartos:** `GET /api/v1/rooms/hotel/{hotelId}` sem `page` devolve todos os quartos do hotel, no formato que o painel usa. Com `?page=0&size=20`, devolve uma página (`size` no máximo 100).
- **Upload depende do Cloudinary:** sem `CLOUDINARY_*` configurado, o envio de imagens falha.
- **Testes de integração dependem do H2:** os testes de autenticação rodam em H2 em memória, não em PostgreSQL.

# 🗺️ Funcionalidades futuras

Planejadas, ainda não implementadas:

- Gerenciamento de usuários e papéis (por exemplo, administrador e leitor).
- Migrations versionadas para o esquema do banco.
- Reservas de quartos, com verificação de disponibilidade por datas. Hoje o projeto não tem nenhuma entidade ou endpoint de reserva.
# 📘 Documentação da API

Com a aplicação rodando, a documentação OpenAPI fica pública, sem login:

- Interface: `http://localhost:8080/swagger-ui.html`
- Especificação em JSON: `http://localhost:8080/v3/api-docs`

A documentação é gerada pelo springdoc a partir dos controllers, então lista as rotas de `/api/v1/hotels` e `/api/v1/rooms`. Ela descreve as rotas, mas não traz exemplos de corpo de requisição nem respostas de erro específicas.
