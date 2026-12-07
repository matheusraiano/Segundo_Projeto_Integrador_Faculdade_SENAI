\# ⚙️ NUCLENAI — API Back-end (`api\_pi`)



API RESTful desenvolvida em \*\*Java 17\*\* com \*\*Spring Boot\*\* e \*\*Spring Data JPA\*\*, responsável por prover os endpoints de autenticação, gerenciamento de usuários, domínios operacionais e registros de telemetria da usina nuclear \*\*NUCLENAI\*\*.



\## 🛠️ Tecnologias Utilizadas



\* \*\*Java 17\*\*

\* \*\*Spring Boot 4.1.1\*\* (Spring Web MVC \& Spring Data JPA)

\* \*\*MySQL\*\* (MySQL Connector/J)

\* \*\*Maven\*\* (com Maven Wrapper incluído)



\## 📁 Estrutura do Projeto



```text

api\_pi/src/main/java/br/com/usina/api\_pi/

├── config/

│   └── CorsConfig.java              # Configuração global de CORS

├── controller/

│   ├── ArquivosController.java      # Endpoints de upload/gestão de arquivos (/arquivos)

│   ├── CircuitosController.java     # CRUD de circuitos (/circuitos)

│   ├── MonitoramentoController.java # CRUD de medições e telemetria (/monitoramento)

│   ├── StatusController.java        # CRUD de status operacionais (/status)

│   ├── TurnosController.java        # CRUD de turnos (/turnos)

│   └── UsuariosController.java      # Autenticação e CRUD de usuários (/usuarios)

├── model/                           # Entidades JPA mapeadas para o banco pi\_usina

└── repository/                      # Interfaces Spring Data JPA

```



\## 🔌 Principais Endpoints



| Recurso | Base URL | Métodos Suportados | Descrição |

| :--- | :--- | :--- | :--- |

| \*\*Autenticação\*\* | `/usuarios/login` | `POST` | Valida credenciais (`email` e `senha`) e retorna dados do usuário |

| \*\*Usuários\*\* | `/usuarios` | `GET`, `POST`, `PUT`, `DELETE` | Gerenciamento de operadores e administradores |

| \*\*Monitoramento\*\* | `/monitoramento` | `GET`, `POST`, `PUT`, `DELETE` | Consulta e registro de medições dos sensores da usina |

| \*\*Circuitos\*\* | `/circuitos` | `GET`, `POST`, `PUT`, `DELETE` | Gerenciamento dos circuitos operacionais |

| \*\*Turnos\*\* | `/turnos` | `GET`, `POST`, `PUT`, `DELETE` | Gerenciamento dos turnos de trabalho |

| \*\*Status\*\* | `/status` | `GET`, `POST`, `PUT`, `DELETE` | Gerenciamento dos estados operacionais |

| \*\*Arquivos\*\* | `/arquivos` | `GET`, `POST`, `PUT`, `DELETE` | Registro e consulta de arquivos de importação (`LONGBLOB`) |



\## 🚀 Como Executar Localmente



1\. \*\*Configure o Banco de Dados\*\*:

&#x20;  Ajuste as credenciais do MySQL em `src/main/resources/application.properties` (ou utilize variáveis de ambiente em produção):

&#x20;  ```properties

&#x20;  spring.datasource.url=jdbc:mysql://localhost:3306/pi\_usina

&#x20;  spring.datasource.username=seu\_usuario

&#x20;  spring.datasource.password=sua\_senha

&#x20;  ```

2\. \*\*Execute a aplicação via Maven Wrapper\*\*:

&#x20;  ```bash

&#x20;  ./mvnw spring-boot:run

&#x20;  ```

&#x20;  \*(No Windows, utilize `mvnw.cmd spring-boot:run`)\*



A API iniciará por padrão em `http://localhost:8080`.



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



1\. \*\*Domínio\*\*: subdomínio gratuito em [duckdns.org](https://www.duckdns.org) apontando para o IP público da EC2 (se o IP da instância mudar, atualizar no painel do DuckDNS).

2\. \*\*Caddy\*\* instalado na EC2, com o seguinte `/etc/caddy/Caddyfile`:

   ```text

   pi-usina-nuclenai.duckdns.org {

       reverse_proxy localhost:8080

   }

   ```

   O Caddy obtém e renova o certificado Let's Encrypt automaticamente.

3\. \*\*Security Group da EC2\*\* (inbound): portas `80` e `443` liberadas para `0.0.0.0/0`. A porta `8080` \*\*não\*\* precisa ficar aberta ao público — o Caddy fala com o Spring Boot via `localhost`.



### Base URL em produção



`https://pi-usina-nuclenai.duckdns.org` — mesma API do ambiente local, só que com TLS (necessário porque o front-end no AWS Amplify é servido em HTTPS, e navegadores bloqueiam chamadas HTTP a partir de páginas HTTPS — erro de *mixed content*).

