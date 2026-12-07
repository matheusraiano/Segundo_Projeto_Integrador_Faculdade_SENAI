\# 🖥️ NUCLENAI — Interface Web (`front\_pi`)



Aplicação front-end desenvolvida em \*\*React 19\*\* e \*\*Vite\*\* para o monitoramento operacional em tempo real da usina nuclear \*\*NUCLENAI\*\*, totalmente integrada à API RESTful Spring Boot.



\## ✨ Funcionalidades



\* \*\*Autenticação por Perfil\*\*: Login para \*\*Administrador\*\* e \*\*Operador\*\*, com controle de acesso à gestão de usuários.

\* \*\*Dashboard em Tempo Real\*\*: Indicadores críticos do reator, status dos circuitos, sensores online e gráficos dinâmicos.

\* \*\*Central de Alertas\*\*: Monitoramento de anomalias (temperatura elevada, vibração acima do limite, etc.) com filtros por nível, status e período.

\* \*\*Histórico \& Gráficos Históricos\*\*: Consulta detalhada de eventos passados e análise temporal de variáveis com \*\*Recharts\*\*.

\* \*\*Sensores \& Equipamentos\*\*: Acompanhamento individualizado por circuito e equipamento com mini-gráficos de tendência.

\* \*\*Relatórios \& Configurações\*\*: Geração de relatórios operacionais/manutenção e personalização dos widgets visíveis no dashboard.



\## 🛠️ Tecnologias Utilizadas



\* \*\*React 19.3\*\* \& \*\*Vite 8.3\*\*

\* \*\*React Router DOM 7\*\* (Roteamento SPA)

\* \*\*Recharts 3\*\* (Visualização de dados e séries temporais)

\* \*\*Lucide React\*\* (Iconografia)



\## 📁 Estrutura do Projeto



```text

front\_pi/src/

├── components/

│   ├── Layout.jsx              # Estrutura base com sidebar responsiva e navegação

│   └── Layout.css

├── pages/

│   ├── Login.jsx               # Tela de autenticação

│   ├── Dashboard.jsx           # Painel principal de telemetria

│   ├── Alertas.jsx             # Gestão e filtragem de alertas

│   ├── Historico.jsx           # Log histórico de eventos

│   ├── Sensores.jsx            # Monitoramento de sensores

│   ├── Equipamentos.jsx        # Visão por circuito/equipamento

│   ├── GraficosHistoricos.jsx  # Análise gráfica de séries temporais

│   ├── Relatorios.jsx          # Emissão de relatórios

│   ├── Configuracoes.jsx       # Preferências do painel

│   └── Usuarios.jsx            # Gestão de usuários (perfil Admin)

└── services/

&#x20;   └── api.js                  # Cliente HTTP centralizado para comunicação com a API

```



\## 🚀 Como Executar



1\. \*\*Instale as dependências\*\*:

&#x20;  ```bash

&#x20;  npm install

&#x20;  ```

2\. \*\*Configure o endereço da API\*\*:

&#x20;  O cliente HTTP está em `src/services/api.js`, na constante `API_BASES`. A primeira entrada é a API em produção (HTTPS, via domínio DuckDNS + Caddy) e a segunda é um fallback para o IP direto da EC2, usado se o domínio estiver fora do ar \(útil apenas em ambiente local, pois o navegador bloqueia chamadas HTTP a partir de páginas HTTPS\):

&#x20;  ```javascript

&#x20;  const API_BASES = [

&#x20;    'https://pi-usina-nuclenai.duckdns.org',  // produção \(HTTPS\)

&#x20;    'http://3.219.114.35:8080',               // fallback \(apenas desenvolvimento local\)

&#x20;  ];

&#x20;  ```

&#x20;  Para apontar para um back-end local, troque a primeira entrada por `http://localhost:8080`.

3\. \*\*Inicie o servidor de desenvolvimento\*\*:

&#x20;  ```bash

&#x20;  npm run dev

&#x20;  ```

&#x20;  Acesse `http://localhost:5173` no navegador.



## 🚀 Deploy \(AWS Amplify\)

O front-end é publicado no \*\*AWS Amplify\*\*, conectado ao repositório Git — todo `git push` dispara build e deploy automáticos.

&#x20;* \*\*URL de produção\*\*: `https://production.d33m7irbc7hz5t.amplifyapp.com`
&#x20;* \*\*API consumida\*\*: `https://pi-usina-nuclenai.duckdns.org` \(obrigatoriamente HTTPS: o Amplify serve a página em HTTPS e navegadores bloqueiam chamadas HTTP a partir de páginas HTTPS, o erro de \*mixed content\*\).

Obs.: como o endereço da API está fixo no código \(`api.js`\), qualquer mudança de URL exige commit e redeploy no Amplify.

