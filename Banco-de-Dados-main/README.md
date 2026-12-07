# 🗄️ NUCLENAI — Banco de Dados (`pi_usina`)

Repositório com a modelagem relacional, scripts SQL de criação e carga massiva (5.000 registros), diagrama Entidade-Relacionamento (DER) e dicionário de dados do sistema de monitoramento operacional **NUCLENAI**.

## 📁 Estrutura do Repositório

```text
Banco/
├── banco1.sql                   # Script DDL para criação do banco pi_usina e suas tabelas
├── 00_antes_insert.sql          # Preparação de sessão (desativa FK checks e autocommit)
├── insert_pi_usina_completo.sql # Carga inicial de usuários, domínios e 5.000 medições
├── 99_depois_insert.sql         # Reabilita restrições, realiza commit e valida contagens
├── DicionarioDeDados.md         # Documentação detalhada de campos, tipos e restrições
└── DIAGRAMA1.jpeg               # Diagrama Entidade-Relacionamento (DER)
```

## 🏗️ Arquitetura do Banco de Dados

O banco relacional **`pi_usina`** (MySQL) é composto por 6 tabelas principais:

* **`usuarios`**: Credenciais e identificação de administradores e operadores do sistema.
* **`circuitos`**: Domínio dos circuitos monitorados (`Contencao`, `Geracao`, `Primario`).
* **`turnos`**: Domínio dos turnos de operação (`Manha`, `Tarde`, `Noite`).
* **`status_operacional`**: Estados operacionais do sistema (ex.: `Normal`, `Alerta`, `Crítico`).
* **`arquivo_importacao`**: Armazenamento de arquivos brutos importados (`LONGBLOB`) vinculados ao usuário responsável.
* **`monitoramento`**: Tabela fato com as telemetrias físico-químicas e chaves estrangeiras para circuitos, turnos, status, arquivos e usuários.

## 🚀 Ordem de Execução dos Scripts

Execute os scripts SQL no seu servidor MySQL na seguinte sequência:

```sql
SOURCE banco1.sql;
SOURCE 00_antes_insert.sql;
SOURCE insert_pi_usina_completo.sql;
SOURCE 99_depois_insert.sql;
```

Ao final, o script `99_depois_insert.sql` exibirá um relatório com a contagem de registros inseridos em cada tabela. Para detalhes sobre tipos de dados e chaves, consulte o arquivo [`DicionarioDeDados.md`](./DicionarioDeDados.md).