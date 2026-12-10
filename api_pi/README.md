# ⚙️ NUCLENAI — API Back-end (`api_pi`)

API RESTful desenvolvida em **Java 17** com **Spring Boot 4.1.1** e **Spring Data JPA**, responsável por prover os endpoints de autenticação, gerenciamento de usuários, domínios operacionais e registros de telemetria da usina nuclear **NUCLENAI**.

## 🛠️ Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 4.1.1** (Spring Web MVC & Spring Data JPA)
- **MySQL** (MySQL Connector/J)
- **Maven** (com Maven Wrapper incluído)
- **spring-security-crypto** (hash de senha com BCrypt — sem Spring Security completo, para não travar todos os endpoints com autenticação obrigatória)

## 📁 Estrutura do Projeto

```text
api_pi/src/main/java/br/com/usina/api_pi/
├── config/
│   ├── CorsConfig.java              # Configuração global de CORS
│   └── PasswordEncoderConfig.java   # Bean BCryptPasswordEncoder
├── controller/
│   ├── ArquivosController.java      # Endpoints de upload/gestão de arquivos (/arquivos)
│   ├── CircuitosController.java     # CRUD de circuitos (/circuitos)
│   ├── MonitoramentoController.java # CRUD de medições e telemetria (/monitoramento)
│   ├── StatusController.java        # CRUD de status operacionais (/status)
│   ├── TurnosController.java        # CRUD de turnos (/turnos)
│   └── UsuariosController.java      # Autenticação e CRUD de usuários (/usuarios)
├── model/                           # Entidades JPA mapeadas para o banco pi_usina
└── repository/                      # Interfaces Spring Data JPA
```

## 🔌 Principais Endpoints

Todos os recursos seguem o padrão REST: `GET /recurso`, `GET /recurso/{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`.

| Recurso | Base URL | Métodos Suportados | Descrição |
| :--- | :--- | :--- | :--- |
| **Autenticação** | `/usuarios/login` | `POST` | Valida credenciais (`email` e `senha`) e retorna dados do usuário |
| **Troca de senha** | `/usuarios/{id}/senha` | `PUT` | Altera a senha (mín. 6 caracteres) |
| **Usuários** | `/usuarios` | `GET`, `POST`, `PUT`, `DELETE` | Gerenciamento de operadores e administradores |
| **Monitoramento** | `/monitoramento` | `GET`, `POST`, `PUT`, `DELETE` | Consulta e registro de medições dos sensores da usina |
| **Circuitos** | `/circuitos` | `GET`, `POST`, `PUT`, `DELETE` | Gerenciamento dos circuitos operacionais |
| **Turnos** | `/turnos` | `GET`, `POST`, `PUT`, `DELETE` | Gerenciamento dos turnos de trabalho |
| **Status** | `/status` | `GET`, `POST`, `PUT`, `DELETE` | Gerenciamento dos estados operacionais |
| **Arquivos** | `/arquivos` | `GET`, `POST`, `PUT`, `DELETE` | Registro e consulta de arquivos de importação (`LONGBLOB`) |

### Fluxo do login

1. Busca o usuário pelo e-mail (case-insensitive).
2. Se a senha no banco é hash BCrypt (começa com `$2`), valida com `BCryptPasswordEncoder.matches`.
3. Se ainda é texto plano (linha legada do SQL inicial), compara direto e **migra para hash na hora**.
4. Garante o `tipo` preenchido: se vazio, infere pelo e-mail.
5. Devolve `{ success, usuario: { id, nome, email, tipo } }` — **a senha nunca sai da API** (`@JsonProperty(WRITE_ONLY)` na entidade).

## 🚀 Como Executar Localmente

1. **Configure o Banco de Dados** — ajuste as credenciais do MySQL em `src/main/resources/application.properties`:

   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/pi_usina
   spring.datasource.username=seu_usuario
   spring.datasource.password=sua_senha
   ```

2. **Execute a aplicação via Maven Wrapper**:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   *(Em Linux/macOS: `./mvnw spring-boot:run`)*

A API inicia por padrão em `http://localhost:8080` (o `ddl-auto=update` do JPA alinha colunas novas automaticamente).

> **Atenção:** o `application.properties` versionado aponta para o RDS da AWS com credenciais de produção. Em repositório público, mova usuário/senha para variáveis de ambiente.

## 🌐 Deploy na AWS (EC2) com HTTPS

A API roda em uma instância **AWS EC2** (IP `3.219.114.35`), com o Spring Boot escutando apenas em `localhost:8080`. O acesso externo é feito por HTTPS, através de um **reverse proxy Caddy** na frente da aplicação.

### Arquitetura

```text
Navegador / Front-end (HTTPS)
        │
        ▼
https://pi-usina-nuclenai.duckdns.org  (certificado Let's Encrypt, renovado automaticamente)
        │
        ▼
Caddy (portas 80 e 443, na EC2)
        │  reverse_proxy
        ▼
Spring Boot (localhost:8080, interno)  ──►  MySQL RDS (database-pi.cfmyz9qspdsy.us-east-1.rds.amazonaws.com:3306)
```

### Como foi configurado

1. **Domínio**: subdomínio gratuito em [duckdns.org](https://www.duckdns.org) apontando para o IP público da EC2 (se o IP da instância mudar, atualizar no painel do DuckDNS).
2. **Caddy** instalado na EC2, com o seguinte `/etc/caddy/Caddyfile`:

   ```text
   pi-usina-nuclenai.duckdns.org {
       reverse_proxy localhost:8080
   }
   ```

   O Caddy obtém e renova o certificado Let's Encrypt automaticamente.
3. **Security Group da EC2** (inbound): portas `80` e `443` liberadas para `0.0.0.0/0`. A porta `8080` **não** fica aberta ao público — o Caddy fala com o Spring Boot via `localhost`.

### Base URL em produção

`https://pi-usina-nuclenai.duckdns.org` — mesma API do ambiente local, só que com TLS (necessário porque o front-end no AWS Amplify é servido em HTTPS, e navegadores bloqueiam chamadas HTTP a partir de páginas HTTPS — erro de *mixed content*).

## 🔗 Veja também

- [`../banco_pi`](../banco_pi) — modelagem, scripts SQL e dicionário de dados
- [`../front_pi`](../front_pi) — interface web (React)
- [`../README.md`](../README.md) — visão geral do projeto
