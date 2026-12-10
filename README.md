# NUCLENAI — Factory Insight

**Plataforma de monitoramento operacional para a usina nuclear Nuclenai Energia S.A.**

Projeto Integrador do curso UniSENAI SP (Turma B, Equipe KMRP / Cerne Insight):

- Pedro Henrique Pereira Peciulis
- Murilo Vincenzo Demarco de Sousa
- Matheus Raiano Santos
- Matheus Gonzaga
- Richard Souza Garcia
- Kamila Souza Binga

---

## 1. O que é este projeto (explicação para qualquer pessoa)

A Nuclenai opera uma usina nuclear com dados de operação espalhados: planilhas, relatórios manuais e sem padronização. Consequência: indicadores demorados, risco de inconsistência e decisões tomadas com dados desatualizados.

O Factory Insight resolve isso reunindo **todos os dados operacionais em um único lugar**. Um operador da usina abre o sistema, faz login e vê em uma tela:

- **Como está a usina agora** (temperatura, pressão, vazão, potência, radiação, vibração, nível de refrigerante e eficiência térmica de cada circuito);
- **Se algo está fora do normal**, com alertas de atenção e críticos classificados automaticamente;
- **O que aconteceu ao longo do tempo**, com histórico de eventos, gráficos por parâmetro e relatórios exportáveis para Excel;
- **Sensores e equipamentos** cadastrados e monitorados;
- **Gestão de usuários**, restrita a administradores.

É um sistema de **apoio à decisão e monitoramento**: ele observa e avisa, nunca controla o reator.

### Em uma frase

> Um painel web que transforma 5.000 medições de sensores da usina em dashboard, alertas, histórico, gráficos e relatórios, com login por perfil (administrador e operador).

---

## 2. Estrutura do repositório

```text
PI/
├── api_pi/                  # Backend — API REST em Java (Spring Boot)
├── front_pi/                # Frontend — SPA em React (Vite)
├── banco_pi/                # Modelagem, scripts SQL e documentação do banco
├── dataset_pi/              # Dataset bruto/tratado e notebooks de tratamento e carga
├── Nuclenai_atualizado.pptx # Apresentação do projeto
├── Requisitos Funcionais.docx
├── Template_Entrega_Projeto_Factory_Insight.docx
└── README.md                # Este arquivo
```

Dentro do backend (`api_pi/src/main/java/br/com/usina/api_pi/`):

```text
├── ApiPiApplication.java    # Classe principal (Spring Boot)
├── config/                 # CorsConfig, PasswordEncoderConfig (BCrypt)
├── controller/             # 6 controladores REST (uma tabela por recurso)
├── model/                  # Entidades JPA (espelham as tabelas do banco)
└── repository/             # Repositórios Spring Data JPA
```

Dentro do frontend (`front_pi/src/`):

```text
├── App.jsx                  # Rotas + guarda de autenticação
├── main.jsx                 # Bootstrap do React + BrowserRouter
├── components/Layout.jsx    # Sidebar, cabeçalho e rodapé da aplicação
├── pages/                   # 10 telas (Login, Dashboard, Alertas, etc.)
├── services/api.js          # Cliente HTTP centralizado (fetch)
└── utils/                   # regras (limiares), alertas, csv, storage
```

---

## 3. Stack tecnológica

| Camada | Tecnologia | Versão |
| :--- | :--- | :--- |
| Frontend | React + React Router | 19.x / 7.x |
| Gráficos | Recharts | 3.x |
| Ícones | lucide-react | — |
| Build do front | Vite | 8.x |
| Backend | Java + Spring Boot (Web MVC, Data JPA) | Java 17 / Boot 4.x |
| Hash de senha | spring-security-crypto (BCrypt) | — |
| Banco de dados | MySQL (RDS, AWS) | 8.x |
| Infraestrutura | AWS (RDS + aplicação na nuvem) | — |

Sem Spring Security completo — deliberadamente, o projeto usa **apenas o módulo de criptografia** (BCrypt) para não travar todos os endpoints com autenticação obrigatória.

---

## 4. Como rodar o projeto do zero

### 4.1. Banco de dados (MySQL)

Se o banco já existe e você quer começar limpo, drope primeiro (as tabelas já criadas fazem o `CREATE TABLE` falhar):

```sql
DROP DATABASE IF EXISTS pi_usina;
```

Depois execute em ordem:

```sql
SOURCE banco1.sql;                  -- cria o banco e as 6 tabelas
SOURCE 00_antes_insert.sql;         -- desliga FK checks e autocommit
SOURCE insert_pi_usina_completo.sql; -- usuários, domínios e 5.000 medições
SOURCE 99_depois_insert.sql;        -- religa tudo, commit e valida contagens
```

Os arquivos estão em `banco_pi/`. O script `99_depois_insert.sql` mostra a contagem final de cada tabela ao terminar.

### 4.2. Backend (API)

Configure `api_pi/src/main/resources/application.properties` com o endereço do seu MySQL:

```properties
spring.datasource.url=jdbc:mysql://SEU_HOST:3306/pi_usina
spring.datasource.username=SEU_USUARIO
spring.datasource.password=SUA_SENHA
```

Rode:

```powershell
cd api_pi
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080` (o `ddl-auto=update` do JPA alinha colunas novas automaticamente).

> **Atenção:** o `application.properties` do repositório aponta para o RDS da AWS com credenciais de produção. Em um repositório público, o ideal é mover usuário/senha para variáveis de ambiente.

### 4.3. Frontend

O endereço da API fica hardcoded em `front_pi/src/services/api.js` (`API_BASE_URL`). Ajuste se necessário e rode:

```powershell
cd front_pi
npm install
npm run dev
```

Acesse o endereço indicado pelo Vite (normalmente `http://localhost:5173`).

### 4.4. Contas padrão

| E-mail | Senha | Perfil |
| :--- | :--- | :--- |
| `admin@nuclenai.com` | `admin123` | admin |
| `operador@nuclenai.com` | `operador123` | operador |

As senhas entram no banco em texto plano via SQL e a API **migra para hash BCrypt automaticamente no primeiro login bem-sucedido**.

---

## 5. O banco de dados (`pi_usina`)

Seis tabelas MySQL, modelagem relacional clássica com uma tabela fato e dimensões de domínio. Documentação completa campo a campo está em [`banco_pi/DicionarioDeDados.md`](banco_pi/DicionarioDeDados.md); o DER está em [`banco_pi/DIAGRAMA1.jpeg`](banco_pi/DIAGRAMA1.jpeg).

| Tabela | Papel | Conteúdo típico |
| :--- | :--- | :--- |
| `usuarios` | Credenciais e perfil | Administrador e Operador |
| `circuitos` | Áreas da usina monitoradas | Contenção, Geração, Primário, Secundário |
| `turnos` | Turnos de operação | Manhã, Tarde, Noite |
| `status_operacional` | Estado da medição | Normal, Alerta, Desligamento |
| `arquivo_importacao` | CSV original da importação (LONGBLOB) | 1 arquivo, 5.000 registros |
| `monitoramento` | **Tabela fato** — as medições | 5.000 registros telemétricos |

A tabela `monitoramento` guarda, por registro: data/hora, circuito, turno, status e nove medidas físico-químicas — temperatura (°C), pressão (bar), vazão (m³/h), potência (MW), radiação (mSv/h), vibração (mm/s), nível de refrigerante (%) e eficiência térmica (%) — além das chaves de origem (arquivo importado e usuário responsável).

Estrutura de `usuarios` (após a revisão de login/senha):

```sql
CREATE TABLE usuarios (
    id    BIGINT AUTO_INCREMENT NOT NULL PRIMARY KEY,
    nome  VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    tipo  VARCHAR(20) NOT NULL DEFAULT 'operador'  -- 'admin' ou 'operador'
);
```

---

## 6. A API REST (backend)

Todos os recursos seguem o mesmo padrão: `GET /recurso`, `GET /recurso/{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`.

### Endpoints por controlador

| Controlador | Base | Observações |
| :--- | :--- | :--- |
| `MonitoramentoController` | `/monitoramento` | CRUD completo das medições |
| `CircuitosController` | `/circuitos` | CRUD completo |
| `TurnosController` | `/turnos` | CRUD completo |
| `StatusController` | `/status` | CRUD completo |
| `ArquivosController` | `/arquivos` | CRUD dos arquivos importados (BLOB) |
| `UsuariosController` | `/usuarios` | CRUD + login + troca de senha |

### Endpoints de login e senha

```text
POST /usuarios/login          { "email": "...", "senha": "..." }
PUT  /usuarios/{id}/senha    { "senha": "novaSenha" }   (mín. 6 caracteres)
```

**Fluxo do login:**

1. Busca o usuário apenas pelo e-mail (case-insensitive).
2. Se a senha no banco é hash BCrypt (começa com `$2`), valida com `BCryptPasswordEncoder.matches`.
3. Se ainda é texto plano (linha legada do SQL inicial), compara direto e **migra para hash na hora**, salvando o novo valor.
4. Garante o `tipo` preenchido: se estiver vazio, infere pelo e-mail (`admin...` → `admin`, senão `operador`).
5. Devolve `{ success, usuario: { id, nome, email, tipo } }` — **a senha nunca sai da API** (anotação `@JsonProperty(WRITE_ONLY)` na entidade).

Criação de usuário (`POST /usuarios`) sempre grava a senha com hash BCrypt e assume `tipo = operador` quando não informado. Troca de senha exige no mínimo 6 caracteres. Atualização (`PUT /usuarios/{id}`) só rehasca a senha se uma nova for enviada; sem senha, mantém a atual.

O CORS está liberado para qualquer origem (`CorsConfig`), o que é adequado para o ambiente acadêmico de demonstração.

---

## 7. O frontend, tela por tela

### Visão não técnica

- **Login** — e-mail e senha; mensagens claras de erro (credencial inválida ou API fora do ar).
- **Dashboard** — a "sala de controle": relógio, estado geral do reator, alertas ativos, sensores online, circuitos online, gráfico de potência do circuito escolhido, medidor de eficiência térmica e anel de disponibilidade. Atualiza sozinho (padrão: a cada 30 s) e mostra os alertas mais recentes.
- **Sensores** — cada circuito gera 5 sensores virtuais (Temperatura, Pressão, Vibração, Fluxo, Radiação) com valor atual, limite, status online/offline e mini-gráfico das últimas 10 leituras. Busca e filtros por tipo e status.
- **Equipamentos** — visão por circuito com sensores online, disponibilidade e estado (Operando / Atenção / Manutenção).
- **Histórico** — todos os eventos de desvio (temperatura, pressão, vibração) com período de 7/30/90 dias, cartões resumo e busca.
- **Gráficos Históricos** — curva de qualquer parâmetro, de qualquer circuito, em janelas de 50 a 1.000 registros, com média/máximo/mínimo e exportação CSV.
- **Alertas** — lista gerada a partir das regras de negócio, com filtros por nível (Crítico/Atenção/Info), busca, modal de detalhes com recomendação, reconhecimento do alerta e exportação CSV.
- **Relatórios** — 3 modelos (operacional, alertas, sensores) em períodos de 24 h a 90 dias; gera e baixa o CSV pronto para Excel.
- **Usuários** (só admin) — listar, cadastrar, trocar senha por linha e excluir (com trava contra excluir a si mesmo).
- **Configurações** — liga/desliga os widgets do dashboard e o intervalo de atualização (5/10/30/60 s).

### Visão técnica

**Roteamento e sessão.** `App.jsx` decide entre `Login` e `Layout + Routes` conforme `usuario`/`userType` persistidos em `localStorage` (via `utils/storage.js`). `/usuarios` só é montada para `userType === 'admin'`; rota catch-all redireciona para `/dashboard`. A sessão é **100% client-side**: não há token JWT nem chamadas autenticadas — as requisições vão sem credencial e a proteção da rota admin é só o guard no front.

**Dashboard.** Carrega monitoramento + circuitos + status em paralelo e faz polling no intervalo configurado. O relógio é um subcomponente isolado para não re-renderizar a página inteira a cada segundo. Deriva a última leitura por circuito, conta alertas ativos por `nivelDe` e mantém memoizações pesadas (`useMemo`). Gráfico de potência filtrado por circuito (o "todos misturado" gera zigue-zague).

**Sensores e equipamentos são derivados, não cadastrados.** A API não tem entidade de sensor; a página constrói sensores virtuais a partir de `TIPOS_SENSOR` em `utils/regras.js` (prefixos TMP/PRS/VIB/FLW/RAD, ex.: `TMP-001`), com valor da última leitura e limite do tipo. Sensor é "online" quando há leitura dentro de 1 hora da referência. Cadastros manuais de sensor/equipamento existem na tela mas ficam em state local, sem persistência.

**Motor de alertas (`utils/alertas.js`).** Determinístico, sem aleatoriedade. Para cada circuito ordena as leituras por data e **dispara alerta somente quando a situação piora de faixa** (normal → atenção → crítico), comparando com a leitura anterior. Além dos limiares simples, detecta padrões compostos: pico súbito de temperatura (+30% e >100 °C, crítico), queda de vazão (>1.000 → <100 m³/h, crítico), radiação cruzando 0,05 mSv/h (atenção), refrigerante <85% (atenção) e eficiência <30% (info).

**Limiares (`utils/regras.js`):**

| Parâmetro | Atenção | Crítico | Regra do sensor virtual |
| :--- | :--- | :--- | :--- |
| Temperatura | 320 °C | 350 °C | máx. 350 °C |
| Pressão | 16 bar | 17 bar | máx. 17 bar |
| Vibração | 8 mm/s | 10 mm/s | máx. 10 mm/s |
| Vazão | — | — | mín. 100 m³/h |
| Radiação | — | — | máx. 0,05 mSv/h |

`nivelDe(valor, parametro)` devolve 0/1/2 (normal/atenção/crítico). Outros helpers: `referenciaTempo` (períodos contam a partir da leitura mais recente, não do relógio — decisão explícita para funcionar com dataset antigo), `estaOnline`, `normalizar` (sem acentos), ordenações que não mutam state.

**Reconhecimento de alerta.** Gravado em `localStorage` (chave `alertasReconhecidos`), por navegador — não há endpoint no backend para isso ainda.

**Relatórios.** Montados no cliente a partir de `getMonitoramento()` filtrado por período relativo, exportados por `utils/csv.js`: separador `;`, vírgula decimal, aspas quando necessário, BOM UTF-8 — ou seja, CSV que abre correto no Excel em português.

**Cliente HTTP (`services/api.js`).** Wrapper de `fetch` com JSON, tratamento de 204 e erro HTTP; `login` e `trocarSenha` têm parsing defensivo e devolvem `{ success, message }` no 401. A base URL vem da lista `API_BASES`: produção em `https://pi-usina-nuclenai.duckdns.org` (HTTPS via Caddy na EC2) com fallback para `http://3.219.114.35:8080` em caso de falha de rede — o fallback só funciona em desenvolvimento local, pois navegadores bloqueiam chamadas HTTP a partir de páginas HTTPS (mixed content). Sem variável de ambiente e sem proxy no Vite: mudança de URL exige editar `api.js` e redeploy.

---

## 8. Arquitetura e fluxo dos dados

```text
CSV da usina (5.000 medições)
        │  importação via SQL (arquivo_importacao guarda o original em BLOB)
        ▼
MySQL pi_usina (RDS/AWS)  ←──  Spring Boot API (JPA/Hibernate, localhost:8080)
        ▲                              │  REST/JSON
        │                              ▼
        └──────────── dados ──  Caddy (EC2, portas 80/443, HTTPS + Let's Encrypt)
        │                              │  reverse_proxy
        │                              ▼
        │                  https://pi-usina-nuclenai.duckdns.org
        │                              │
        │                              ▼
        └──────────── dados ── React SPA (Vite, porta 5173 / Amplify em HTTPS)
                                       │
                                       ▼
                            Dashboard, alertas, gráficos, relatórios
```

Em produção o SPA é servido pelo **AWS Amplify** (`https://production.d33m7irbc7hz5t.amplifyapp.com`) e consome a API pelo domínio HTTPS acima; a API roda em EC2 com o Spring Boot restrito ao `localhost:8080`, exposto ao mundo apenas através do Caddy.

A aplicação foi projetada como **ferramenta de leitura e análise**: o processamento pesado (classificação de alertas, estatísticas, filtros) acontece no navegador sobre o dataset carregado, e o backend serve os dados CRUD puros. Os requisitos do documento oficial (login/logoff, alertas com reconhecimento, histórico, filtros, dashboard configurável, gráficos, relatórios, sensores, equipamentos e gestão de usuários) estão todos contemplados na interface.

---

## 9. Segurança: o que está pronto e o que é conhecido como limitação

**Pronto:**

- Senhas com hash BCrypt (nunca em texto plano no banco, exceto a linha inicial do SQL que migra sozinha no primeiro login);
- Senha nunca é devolvida pela API (WRITE_ONLY na serialização);
- Login com mensagem genérica ("Email ou senha inválidos") sem revelar qual campo errou;
- Perfil de admin validado no backend na criação/edição;
- Troca de senha com tamanho mínimo.

**Limitações conhecidas (para evolução futura):**

1. **Sessão sem token.** A sessão vive no `localStorage`; não há JWT nem validação de permissão no backend — os endpoints de administração (ex.: deletar usuário) aceitam qualquer chamada. Qualquer pessoa pode editar o localStorage e se passar por admin.
2. **CORS aberto para qualquer origem.**
3. **Sem paginação.** `GET /monitoramento` devolve as 5.000 linhas inteiras e o Dashboard as recarrega a cada ciclo de polling.
4. **Credenciais do banco** dentro do `application.properties` versionado.
5. **Sensores/equipamentos cadastrados manualmente e reconhecimento de alertas** não persistem (state local / localStorage).

Esses pontos são compatíveis com o escopo acadêmico e as premissas do projeto (dados simulados, apenas monitoramento), e formam a lista natural de próximos passos junto com testes automatizados.

---

## 10. Referências rápidas

- Dicionário de dados completo: [`banco_pi/DicionarioDeDados.md`](banco_pi/DicionarioDeDados.md)
- DER: [`banco_pi/DIAGRAMA1.jpeg`](banco_pi/DIAGRAMA1.jpeg)
- Dataset e notebooks de tratamento/carga: [`dataset_pi/README.md`](dataset_pi/README.md)
- Requisitos funcionais oficiais: `Requisitos Funcionais.docx`
- Apresentação do projeto: `Nuclenai_atualizado.pptx`
- README do frontend: [`front_pi/README.md`](front_pi/README.md)
- README do backend: [`api_pi/README.md`](api_pi/README.md)
- README do banco: [`banco_pi/README.md`](banco_pi/README.md)

---

*Projeto acadêmico com dados simulados. O sistema é uma ferramenta de monitoramento e apoio à decisão e não realiza controle direto do reator.*
