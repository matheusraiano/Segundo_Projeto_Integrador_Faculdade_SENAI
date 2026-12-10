# 🗄️ NUCLENAI — Banco de Dados (`pi_usina`)

Pasta com a modelagem relacional, scripts SQL de criação e carga massiva (5.000 registros), diagrama Entidade-Relacionamento (DER) e dicionário de dados do sistema de monitoramento operacional **NUCLENAI**.

## 📁 Estrutura da Pasta

```text
banco_pi/
├── banco1.sql                   # Script DDL: cria o banco pi_usina e as 6 tabelas
├── 00_antes_insert.sql          # Preparação de sessão (desativa FK checks e autocommit)
├── insert_pi_usina_completo.sql # Carga inicial de usuários, domínios e 5.000 medições
├── 99_depois_insert.sql         # Reabilita restrições, realiza commit e valida contagens
├── DicionarioDeDados.md         # Documentação detalhada de campos, tipos e restrições
└── DIAGRAMA1.jpeg               # Diagrama Entidade-Relacionamento (DER)
```

## 🏗️ Arquitetura do Banco de Dados

O banco relacional **`pi_usina`** (MySQL 8) é composto por 6 tabelas:

- **`usuarios`**: Credenciais e identificação de administradores e operadores do sistema.
- **`circuitos`**: Domínio dos circuitos monitorados (`Contencao`, `Geracao`, `Primario`, `Secundario`).
- **`turnos`**: Domínio dos turnos de operação (`Manha`, `Tarde`, `Noite`).
- **`status_operacional`**: Estados operacionais da medição (`Normal`, `Alerta`, `Desligamento`).
- **`arquivo_importacao`**: Armazenamento do CSV original importado (`LONGBLOB`), vinculado ao usuário responsável.
- **`monitoramento`**: **Tabela fato** — as 5.000 telemetrias físico-químicas, com chaves estrangeiras para circuitos, turnos, status, arquivos e usuários.

A tabela `monitoramento` guarda, por registro: data/hora, circuito, turno, status e as medidas — temperatura (°C), pressão (bar), vazão (m³/h), potência (MW), radiação (mSv/h), vibração (mm/s), nível de refrigerante (%) e eficiência térmica (%).

## 🚀 Ordem de Execução dos Scripts

Se o banco já existe e você quer começar limpo, drope primeiro (as tabelas já criadas fazem o `CREATE TABLE` falhar):

```sql
DROP DATABASE IF EXISTS pi_usina;
```

Depois execute os scripts no seu servidor MySQL, nesta sequência:

```sql
SOURCE banco1.sql;                  -- cria o banco e as 6 tabelas
SOURCE 00_antes_insert.sql;         -- desliga FK checks e autocommit
SOURCE insert_pi_usina_completo.sql; -- usuários, domínios e 5.000 medições
SOURCE 99_depois_insert.sql;        -- religa tudo, commit e valida contagens
```

Ao final, o script `99_depois_insert.sql` exibe a contagem de registros de cada tabela.

## 📚 Documentação

- Dicionário de dados completo (campo a campo): [`DicionarioDeDados.md`](./DicionarioDeDados.md)
- DER: [`DIAGRAMA1.jpeg`](./DIAGRAMA1.jpeg)

## 🔗 Veja também

- [`../dataset_pi`](../dataset_pi) — dataset bruto/tratado e notebooks de carga
- [`../api_pi`](../api_pi) — API REST que consome este banco
- [`../README.md`](../README.md) — visão geral do projeto
