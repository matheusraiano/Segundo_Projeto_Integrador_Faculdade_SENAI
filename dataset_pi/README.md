# 📊 NUCLENAI — Dataset & Pipeline de Dados

Pasta com os dados brutos, os dados tratados e os notebooks Jupyter responsáveis pela análise exploratória, limpeza e ingestão dos 5.000 registros de telemetria operacional da usina nuclear em banco MySQL na nuvem.

## 📁 Estrutura da Pasta

```text
dataset_pi/
├── 07_monitoramento_usina_nuclear_industrial.csv            # Dataset bruto original (5.000 registros)
├── 07_monitoramento_usina_nuclear_industrial_TRATADOS.csv   # Dataset limpo e normalizado
├── Dataset-Usina.ipynb                                      # Notebook de análise exploratória e tratamento
└── Database - Nuvem.ipynb                                    # Notebook de conexão e carga no MySQL (nuvem)
```

## 📋 Variáveis Monitoradas

O conjunto de dados contempla medições físico-químicas e operacionais organizadas por data/hora, circuito (`Primario`, `Secundario`, `Geracao`, `Contencao`), turno (`Manha`, `Tarde`, `Noite`) e status operacional:

- **Temperatura (`temperatura_c`)**: Temperatura operacional em graus Celsius (°C).
- **Pressão (`pressao_bar`)**: Pressão do sistema em bar.
- **Vazão (`vazao_m3_h`)**: Vazão do fluido em metros cúbicos por hora (m³/h).
- **Potência (`potencia_mw`)**: Potência gerada em megawatts (MW).
- **Radiação (`radiacao_msv_h`)**: Nível de radiação em milisieverts por hora (mSv/h).
- **Vibração (`vibracao_mm_s`)**: Vibração mecânica em milímetros por segundo (mm/s).
- **Nível de Refrigerante (`nivel_refrigerante_pct`)**: Percentual do nível de refrigerante (%).
- **Eficiência Térmica (`eficiencia_termica_pct`)**: Rendimento térmico do ciclo (%).

## 🧪 Tratamento Realizado (`Dataset-Usina.ipynb`)

Executado em Google Colab, o notebook:

1. Inspeciona tipos, dimensões e valores nulos do dataset bruto;
2. Preenche nulos de `temperatura_c`, `pressao_bar`, `nivel_refrigerante_pct` e `status_operacional` (moda) com as medianas/moda dos valores válidos;
3. Corrige valores impossíveis (pressão/vazão/potência negativas, nível e eficiência fora de 0–100%) substituindo pela mediana;
4. Normaliza `turno` e `circuito` (padronização de caixa e remoção de espaços);
5. Reclasifica inconsistências de domínio: status `Normal` com radiação > 0,20 mSv/h vira `Desligamento`, e `Desligamento` com radiação > 900 mSv/h zera a potência;
6. Remove as colunas auxiliares `arquivo_origem` e `usuario_importacao`;
7. Exporta o resultado em `07_monitoramento_usina_nuclear_industrial_TRATADOS.csv`.

## ☁️ Carga no Banco (`Database - Nuvem.ipynb`)

O notebook baixa o dataset tratado do Google Drive, conecta a uma instância MySQL na nuvem (usuário, senha e endpoint pedidos via `getpass`, sem expor credenciais), cria o banco e popula a tabela com `pandas.to_sql`.

## 🚀 Como Executar

1. **Pré-requisitos**: Python 3.9+ e Jupyter Notebook ou Google Colab.
2. **Instale as dependências**:

   ```bash
   pip install pandas sqlalchemy pymysql googledrivedownloader
   ```

3. **Tratamento de dados**: execute `Dataset-Usina.ipynb` para reproduzir a inspeção, a limpeza e a geração do arquivo `_TRATADOS.csv`.
4. **Carga no banco**: execute `Database - Nuvem.ipynb` informando usuário, senha e endpoint da instância MySQL para criar a base e popular a tabela.

## 🔗 Veja também

- [`../banco_pi`](../banco_pi) — modelagem relacional e scripts SQL do banco `pi_usina`
- [`../README.md`](../README.md) — visão geral do projeto
