# 🚗 CompartiCar

Plataforma web de aluguel de carros entre particulares (*peer-to-peer*), desenvolvida para conectar proprietários de veículos disponíveis a locatários de forma simples, segura e rastreável.

- **Repositório Oficial:** [Acessar repositório no GitHub](https://github.com/MoisesLucarellyDev/comparticar)
- **Protótipo Navegável:** [Acessar protótipo no Figma](https://www.figma.com/design/WyxCti9tEjinhSVVxXtsT3/Fluxo-Telas-Comparticar?node-id=1-3&t=v5Zdkflz373a3mOB-1)

---

## 🎯 Objetivo do Sistema

O **CompartiCar** tem como objetivo formalizar e facilitar o compartilhamento de veículos particulares por meio de um fluxo completo e digital de locação — abrangendo cadastro, anúncio, busca por disponibilidade, reserva, pagamento simulado, vistorias de retirada e devolução, avaliações mútuas e registro de denúncias — oferecendo previsibilidade, transparência e segurança para proprietários e locatários.

---

## 🧩 Descrição do Problema

Muitos automóveis particulares permanecem ociosos na maior parte do tempo, gerando custos fixos sem retorno financeiro, enquanto pessoas que precisam de um carro por poucos dias enfrentam locadoras tradicionais com tarifas elevadas, burocracia e baixa oferta em cidades de pequeno e médio porte (como Pau dos Ferros - RN). Quando o aluguel ocorre diretamente entre pessoas, costuma ser combinado de maneira informal por aplicativos de mensagens e acordos verbais, sem controle de agenda, cálculo padronizado de diárias ou registro técnico das condições do veículo na retirada e na devolução — o que gera conflitos de datas, insegurança e disputas sobre danos.

---

## ✨ Principais Funcionalidades

- **Gestão de Usuários:** Cadastro e autenticação de Proprietários e Locatários com proteção de credenciais via hash **BCrypt**.
- **Gestão de Veículos e Anúncios:** Cadastro de veículos (placa única, marca, modelo, ano, câmbio, combustível, lugares, quilometragem, consumo e estado de conservação) e publicação de anúncios com valor da diária, localização e regras.
- **Busca e Disponibilidade:** Consulta de anúncios disponíveis por cidade/período com cálculo automático do valor total (diárias + taxa de serviço).
- **Ciclo Completo de Reservas:** Solicitação pelo locatário (`PENDENTE`), aprovação/recusa pelo proprietário (`APROVADA` / `RECUSADA`), bloqueio contra conflito de datas e acompanhamento até a conclusão (`EM_ANDAMENTO` → `CONCLUIDA`).
- **Pagamento Simulado:** Registro e consulta de pagamento vinculado a reservas aprovadas.
- **Vistorias de Retirada e Devolução:** Registro técnico de quilometragem, nível de combustível e observações no início e no encerramento da locação.
- **Avaliações e Denúncias:** Avaliação mútua pós-locação (nota de 1 a 5 e comentário) e canal de denúncia de irregularidades.

---

## 🛠️ Tecnologias Utilizadas

| Camada | Tecnologias | Descrição |
| :--- | :--- | :--- |
| **Front-end** | React, Vite, JavaScript (ES6+), CSS3 | Interface web responsiva organizada por fluxos funcionais e consumo REST centralizado via `Fetch API` (`src/api.js`). |
| **Back-end** | Java (JDK 17+), Spring Boot, Maven | API REST estruturada em camadas (`Controller`, `Service`, `Repository`, `Model`) com regras de negócio e validações. |
| **Persistência (ORM)** | Spring Data JPA, Hibernate | Mapeamento objeto-relacional das entidades e atualização automática do esquema relacional. |
| **Banco de Dados** | PostgreSQL (Supabase) | Banco relacional na nuvem conectado via *Session Pooler* com SSL (`sslmode=require`). |
| **Segurança** | BCrypt | Criptografia unidirecional das senhas no cadastro e verificação no login sem expor dados sensíveis no JSON. |
| **Modelagem e Design** | Figma, Lucidchart / Draw.io, Postman | Prototipação navegável, diagramas UML/DER e validação dos endpoints REST. |

---

## 📁 Estrutura do Projeto

```text
comparticar/
├── README.md                          # Documentação principal do repositório
├── prototype/                         # (Opcional) Artefatos e telas exportadas do Figma
├── comparticar-api/                   # Back-end (Java + Spring Boot + Maven)
│   ├── pom.xml                        # Dependências e configuração do build Maven
│   ├── mvnw / mvnw.cmd                # Maven Wrapper
│   └── src/
│       └── main/
│           ├── java/com/comparticar/
│           │   ├── controller/        # Endpoints REST (/api/usuarios, /veiculos, /anuncios, /reservas, /avaliacoes, /denuncias)
│           │   ├── service/           # Regras de negócio, cálculos e validações
│           │   ├── repository/        # Interfaces Spring Data JPA para acesso ao PostgreSQL
│           │   ├── model/             # Entidades JPA e Enumerações de status
│           │   └── dto/               # Objetos de transferência de dados
│           └── resources/
│               └── application.properties.example
└── comparticar-web/                   # Front-end (React + Vite)
    ├── package.json                   # Dependências e scripts npm
    ├── index.html                     # Ponto de entrada HTML
    └── src/
        ├── api.js                     # Cliente HTTP centralizado (Fetch API para http://localhost:8080/api)
        ├── App.jsx                    # Componente raiz, navegação e controle de estado/sessão
        ├── components/                # Componentes e abas (Explorar, Proprietário, Reservas, Vistorias, Avaliações, Denúncias)
        └── main.jsx                   # Inicialização da aplicação React
```

---

## 🚀 Instruções de Execução

### Pré-requisitos
- **Java JDK** (17 ou superior)
- **Node.js** (18 ou superior) e **npm**
- Banco **PostgreSQL / Supabase** configurado em `comparticar-api/src/main/resources/application.properties`

### 1. Clonar o repositório
```bash
git clone https://github.com/MoisesLucarellyDev/comparticar
cd comparticar
```

### 2. Executar o Back-end (`comparticar-api`)
```bash
cd comparticar-api
./mvnw spring-boot:run
```
> A API ficará disponível em `http://localhost:8080/api`.

### 3. Executar o Front-end (`comparticar-web`)
Em outro terminal:
```bash
cd comparticar-web
npm install
npm run dev
```
> Acesse a interface web em `http://localhost:5173`.

---

## 🎨 Link do Protótipo

- **Protótipo Navegável (Figma):** [Acessar protótipo interativo](https://www.figma.com/design/WyxCti9tEjinhSVVxXtsT3/Fluxo-Telas-Comparticar?node-id=1-3&t=v5Zdkflz373a3mOB-1)

---

## 👥 Integrantes da Equipe

- **Angela Maria de Aquino Souza** — Gerente do Projeto
- **Moisés Lucarelly Pereira da Silva** — Desenvolvedor Back-end e Banco de Dados
- **Pedro Emanuel da Silva David** — Analista de Requisitos
- **Pedro Lucas da Silva Lima** — Desenvolvedor Front-end
- **Thiago da Silva Lima** — Testador e Documentador

---

## 📊 Status Atual do Desenvolvimento

O projeto é conduzido utilizando o framework **Scrum**, organizado em **Sprints** iterativas com priorização contínua do **Product Backlog**, definição de **Sprint Backlog** e validação dos entregáveis ao final de cada ciclo (*Sprint Review*). Atualmente, o **MVP funcional (Incremento do Produto)** está concluído, com as histórias de maior valor de negócio entregues e integradas de ponta a ponta (**React + Spring Boot + PostgreSQL/Supabase**):

- **Concluído nas Sprints anteriores (*Done*):** cadastro e autenticação com criptografia **BCrypt**, gestão de veículos e anúncios, busca de disponibilidade, solicitação e aprovação de reservas, pagamento simulado, vistorias de retirada e devolução, avaliações mútuas e registro de denúncias.
- **Priorizado no Product Backlog (próximas Sprints):** painel administrativo completo de moderação, exportação de relatórios em CSV, expiração automática de reservas pendentes após 48 horas e upload múltiplo de fotos em disco.
