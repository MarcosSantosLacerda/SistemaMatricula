---

# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web que informatiza as **matrículas de uma universidade**: a secretaria monta o currículo de cada semestre, os alunos se matriculam dentro do período aberto e os professores acompanham suas turmas — tudo com **login obrigatório** e regras de negócio aplicadas automaticamente.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        O <b>Sistema de Matrículas</b> foi desenvolvido no <b>Laboratório 03</b> da disciplina de <b>Desenvolvimento e Integração de Aplicações Web (DIAW)</b>, do curso de <b>Engenharia de Software da PUC Minas</b>. Ele permite que a <i>secretaria</i> gerencie semestres, cursos, disciplinas, professores e alunos; que o <i>aluno</i> escolha até <b>4 disciplinas obrigatórias</b> e <b>2 optativas</b> durante o período de matrículas; e que o <i>professor</i> consulte os alunos matriculados em cada uma de suas disciplinas. Ao fim do período, disciplinas com <b>menos de 3 alunos são canceladas</b> e cada disciplina aceita no máximo <b>60 inscritos</b>. Ao confirmar a inscrição, o <b>sistema de cobranças é notificado</b>. O back-end é construído com <b>Spring Boot 4</b> (Java 25), o front-end com <b>React + Vite</b> e a persistência é feita no <b>MongoDB Atlas</b>.
      </div>
    </td>
    <td>
      <div>
        <img src="https://joaopauloaramuni.github.io/image/logo_ES_vertical.png" alt="Logo do Projeto" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

[![Versão](https://img.shields.io/badge/Versão-v1.0.0-blue?style=for-the-badge)](#) ![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.x-007ec6?style=for-the-badge&logo=springboot&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-3.9+-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white) ![React](https://img.shields.io/badge/React-19-007ec6?style=for-the-badge&logo=react&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-7-007ec6?style=for-the-badge&logo=vite&logoColor=white) ![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white) ![GitHub license](https://img.shields.io/badge/Licença-MIT-007ec6?style=for-the-badge&logo=opensourceinitiative)

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Regras de Negócio](#-regras-de-negócio)
- [Modelo de Análise](#-modelo-de-análise)
  - [Diagrama de Casos de Uso](#diagrama-de-casos-de-uso)
  - [Histórias de Usuário](#histórias-de-usuário)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
  - [Diagrama de Classes](#diagrama-de-classes)
  - [Diagrama de Arquitetura](#diagrama-de-arquitetura)
  - [API REST](#api-rest)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#-variáveis-de-ambiente)
  - [Instalação de Dependências](#-instalação-de-dependências)
  - [Inicialização do Banco de Dados (MongoDB Atlas)](#-inicialização-do-banco-de-dados-mongodb-atlas)
  - [Como Executar a Aplicação](#-como-executar-a-aplicação)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 🌐 **Demo Online:** _não publicada (execução local — veja [Instalação e Execução](#-instalação-e-execução))_
* 📖 **Repositório:** [`<URL_DO_SEU_REPOSITÓRIO>`](<URL_DO_SEU_REPOSITÓRIO>)
  > 📚 **Descrição:** Código-fonte, modelos UML e histórico de versões.
* 📄 **Diagramas em PlantUML:** [`docs/casos-de-uso.puml`](./docs/casos-de-uso.puml) | [`docs/classes.puml`](./docs/classes.puml)

---

## 📝 Sobre o Projeto

Uma universidade pretende **informatizar seu processo de matrículas**. Hoje esse controle depende de processos manuais, o que dificulta saber, em tempo real, quantos alunos estão inscritos em cada disciplina, impedir excesso de vagas e decidir quais disciplinas realmente serão ofertadas.

Este projeto resolve esse problema oferecendo:

- **Para a secretaria:** controle completo do currículo semestral (semestres, cursos, disciplinas, professores e alunos) e o encerramento automatizado do período de matrículas, que confirma ou cancela disciplinas.
- **Para o aluno:** matrícula e cancelamento online, com validação imediata das regras (limite de obrigatórias/optativas, vagas, período).
- **Para o professor:** consulta da lista de alunos matriculados em suas disciplinas.
- **Para o financeiro:** notificação do sistema de cobranças quando o aluno confirma sua inscrição no semestre.

**Contexto:** projeto acadêmico (Laboratório 03 — 5 pontos) da disciplina DIAW, seguindo o processo: modelo de análise → projeto estrutural → autenticação → protótipo funcional → correção dos diagramas.

> [!NOTE]
> O sistema de cobranças é externo à universidade; neste protótipo ele é **simulado** por um log (`LogCobrancaClient`), isolado atrás da interface `CobrancaClient` para facilitar a integração real.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação Segura:** login obrigatório para todos os perfis (aluno, professor, secretaria), senha com hash **BCrypt** e sessão por token.
- 🗓️ **Gestão de Semestres:** criação de semestres com período de matrículas e encerramento com avaliação automática das disciplinas.
- 📚 **Currículo:** cadastro de cursos (nome e créditos) e de disciplinas por semestre, com professor responsável.
- 👥 **Cadastro de Usuários:** professores e alunos, com login e senha inicial.
- ✅ **Matrícula Online:** até 4 obrigatórias + 2 optativas, com cancelamento durante o período.
- 📊 **Ocupação em Tempo Real:** barra de ocupação por disciplina (mínimo 3, máximo 60) e situação (aberta, lotada, confirmada, cancelada).
- 👨‍🏫 **Painel do Professor:** lista de alunos por disciplina, restrita às disciplinas que ele leciona.
- 💳 **Integração com Cobranças:** notificação ao confirmar a inscrição do semestre.

---

## 📏 Regras de Negócio

| # | Regra | Onde é aplicada |
|---|---|---|
| RN01 | Todo usuário possui senha; o acesso exige login válido | `AuthService`, `SecurityConfig` |
| RN02 | Um curso tem nome, número de créditos e várias disciplinas | `Curso`, `Disciplina` |
| RN03 | Cada aluno pode ter até **4 obrigatórias** e **2 optativas** por semestre | `MatriculaService.matricular` |
| RN04 | Matrículas e cancelamentos só ocorrem **dentro do período de matrículas** | `Semestre.periodoAberto` |
| RN05 | Ao fim do período, disciplina com **menos de 3 alunos é cancelada**; com 3 ou mais fica **ativa** | `SemestreService.encerrarPeriodo` |
| RN06 | Máximo de **60 alunos** por disciplina; ao atingir, as inscrições se encerram (`LOTADA`) e reabrem se alguém cancelar | `MatriculaService` |
| RN07 | Após a inscrição do aluno no semestre, o **sistema de cobranças é notificado** | `MatriculaService.confirmar` → `CobrancaClient` |
| RN08 | Professores consultam os alunos **apenas das suas disciplinas** | `MatriculaService.alunosDaDisciplina` |
| RN09 | Somente a secretaria gerencia semestres, cursos, disciplinas, professores e alunos | `@PreAuthorize` nos controllers |

---

## 🧭 Modelo de Análise

### Diagrama de Casos de Uso

```mermaid
flowchart LR
  Sec([Secretaria]):::ator
  Prof([Professor]):::ator
  Alu([Aluno]):::ator
  Cob([Sistema de Cobranças]):::ext

  subgraph SISTEMA[Sistema de Matrículas]
    UC01(UC01 Autenticar)
    UC02(UC02 Gerenciar semestres e período)
    UC03(UC03 Gerenciar cursos)
    UC04(UC04 Gerenciar disciplinas / currículo)
    UC05(UC05 Cadastrar professores)
    UC06(UC06 Cadastrar alunos)
    UC07(UC07 Encerrar período de matrículas)
    UC07a(Avaliar disciplinas: mínimo 3 alunos)
    UC08(UC08 Matricular-se)
    UC09(UC09 Cancelar matrícula)
    UC10(UC10 Consultar disciplinas)
    UC11(UC11 Confirmar inscrição do semestre)
    UC12(UC12 Consultar alunos da disciplina)
  end

  Sec --- UC02 & UC03 & UC04 & UC05 & UC06 & UC07
  Prof --- UC12
  Alu --- UC08 & UC09 & UC10 & UC11
  UC11 --- Cob
  UC07 -. include .-> UC07a
  UC02 & UC08 & UC12 -. include .-> UC01
  classDef ator fill:#e3f0f5,stroke:#0b5c7a;
  classDef ext fill:#fbf0dc,stroke:#a86a00;
```

> A versão em notação UML padrão (PlantUML) está em [`docs/casos-de-uso.puml`](./docs/casos-de-uso.puml).

### Histórias de Usuário

#### 🔐 Autenticação

- **US01 — Entrar no sistema.** Como *usuário (aluno, professor ou secretaria)*, quero entrar com meu usuário e senha, para acessar apenas as funções do meu perfil.
  - Login inválido exibe "Usuário ou senha inválidos" e não concede acesso.
  - Senhas são armazenadas com hash BCrypt.
  - Rotas protegidas retornam 401 sem sessão e 403 para perfil não autorizado.

#### 🏛️ Secretaria

- **US02 — Gerenciar semestres.** Como *secretaria*, quero criar um semestre com início e fim do período de matrículas, para controlar quando os alunos podem se matricular.
  - O fim do período deve ser posterior ao início.
- **US03 — Gerenciar cursos.** Como *secretaria*, quero cadastrar cursos com nome e total de créditos, para organizar as disciplinas.
- **US04 — Montar o currículo do semestre.** Como *secretaria*, quero cadastrar disciplinas (código, nome, créditos, curso e professor) em um semestre, para que os alunos possam escolhê-las.
  - Disciplina com alunos matriculados não pode ser excluída.
- **US05 — Cadastrar professores.** Como *secretaria*, quero cadastrar professores com login e senha inicial, para que acessem o sistema.
- **US06 — Cadastrar alunos.** Como *secretaria*, quero cadastrar alunos com matrícula, curso, login e senha inicial, para que possam se matricular.
  - Login duplicado é rejeitado.
- **US07 — Encerrar o período de matrículas.** Como *secretaria*, quero encerrar as matrículas de um semestre, para que o sistema confirme ou cancele as disciplinas.
  - Disciplinas com 3 ou mais alunos passam a *Confirmada*.
  - Disciplinas com menos de 3 alunos passam a *Cancelada*, junto com suas matrículas.

#### 🎒 Aluno

- **US08 — Matricular-se em disciplinas.** Como *aluno*, quero me matricular em até 4 disciplinas obrigatórias e 2 optativas, para montar minha grade do semestre.
  - Só é possível dentro do período de matrículas.
  - Não é possível exceder 4 obrigatórias nem 2 optativas.
  - Não é possível se matricular duas vezes na mesma disciplina.
  - Disciplina lotada (60 inscritos) ou cancelada não aceita matrícula.
- **US09 — Cancelar matrícula.** Como *aluno*, quero cancelar uma matrícula feita anteriormente durante o período de matrículas, para ajustar minha grade.
  - Ao cancelar em disciplina lotada, a vaga é reaberta.
- **US10 — Consultar disciplinas.** Como *aluno*, quero ver as disciplinas do semestre com professor, ocupação e situação, para decidir onde me matricular.
- **US11 — Confirmar inscrição.** Como *aluno*, quero confirmar minha inscrição no semestre, para que o sistema de cobranças seja notificado e eu seja cobrado pelas disciplinas.

#### 👨‍🏫 Professor

- **US12 — Consultar alunos matriculados.** Como *professor*, quero ver quais alunos estão matriculados em cada uma das minhas disciplinas, para me preparar para as aulas.
  - Não é possível ver alunos de disciplinas de outros professores.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Framework/Biblioteca:** React 19
* **Linguagem/Superset:** JavaScript ES6+ (JSX)
* **Estilização:** CSS puro (variáveis CSS, layout responsivo)
* **Gerenciamento de Estado:** React Hooks (`useState`, `useEffect`) e hook próprio `useLoad`
* **Build Tool:** Vite 7

### 🖥️ Back-end

* **Linguagem/Runtime:** Java 25 (JDK)
* **Framework:** Spring Boot 4.0.x (Web MVC, Validation)
* **Banco de Dados:** MongoDB Atlas
* **Acesso a dados:** Spring Data MongoDB
* **Autenticação:** Spring Security + BCrypt + token de sessão opaco (coleção `sessoes`)
* **Build:** Apache Maven

### ⚙️ Infraestrutura & Ferramentas

* **Nuvem:** MongoDB Atlas (banco gerenciado)
* **Controle de versão:** Git e GitHub
* **Modelagem:** Mermaid (no README) e PlantUML (`/docs`)

---

## 🏗 Arquitetura

O back-end segue uma **arquitetura em camadas** (Controller → Service → Repository), consumida por uma SPA React via API REST/JSON.

- **Controller:** expõe os endpoints REST e aplica a autorização por perfil (`@PreAuthorize`).
- **Service:** concentra as regras de negócio (limites de matrícula, período, mínimo/máximo de alunos).
- **Repository:** acesso ao MongoDB via Spring Data.
- **Model:** documentos persistidos (herança `Usuario` → `Aluno`/`Professor`/`Secretaria`).
- **DTO:** objetos de entrada e saída (records Java), evitando expor entidades.
- **Config/Security:** `TokenAuthFilter` valida o `Authorization: Bearer <token>` contra a coleção `sessoes`; CORS liberado para o front-end.
- **Padrões adotados:** Repository, Service Layer, DTO, Strategy/Port (`CobrancaClient` com implementação substituível) e tratamento global de exceções (`@RestControllerAdvice`).

**Decisões e limitações:** sessão por token opaco (simples de explicar e de invalidar no logout); o limite de 60 alunos é verificado antes de gravar — em cenários de alta concorrência seria necessário um controle atômico (ex.: `$inc` condicional).

### Diagrama de Classes

```mermaid
classDiagram
  class Usuario {
    <<abstract>>
    -String id
    -String nome
    -String login
    -String senhaHash
    +getPapel() Papel
  }
  class Aluno { -String matricula; -String cursoId }
  class Professor { -String departamento }
  class Secretaria { -String setor }
  class Curso { -String id; -String nome; -int creditos }
  class Semestre {
    -String id
    -String rotulo
    -LocalDate inicioMatricula
    -LocalDate fimMatricula
    -boolean matriculasEncerradas
    +periodoAberto(LocalDate) boolean
  }
  class Disciplina {
    -String id
    -String codigo
    -String nome
    -int creditos
    -StatusDisciplina status
    +MINIMO_ALUNOS = 3
    +MAXIMO_ALUNOS = 60
    +atingiuMinimo(long) boolean
    +atingiuMaximo(long) boolean
  }
  class Matricula {
    -String id
    -TipoMatricula tipo
    -StatusMatricula status
    -Instant criadaEm
  }
  class MatriculaService {
    +matricular(Aluno, MatriculaRequest)
    +cancelar(Aluno, String)
    +confirmar(Aluno, String)
    +alunosDaDisciplina(Usuario, String)
  }
  class SemestreService { +encerrarPeriodo(String) Semestre }
  class CobrancaClient {
    <<interface>>
    +notificarInscricao(Aluno, Semestre, List~Disciplina~)
  }

  Usuario <|-- Aluno
  Usuario <|-- Professor
  Usuario <|-- Secretaria
  Curso "1" o-- "*" Disciplina
  Semestre "1" o-- "*" Disciplina
  Professor "1" --> "*" Disciplina : leciona
  Aluno "1" --> "*" Matricula
  Disciplina "1" --> "*" Matricula
  Aluno "*" --> "1" Curso
  MatriculaService ..> CobrancaClient
  MatriculaService ..> Matricula
  SemestreService ..> Disciplina
  CobrancaClient <|.. LogCobrancaClient
```

### Diagrama de Arquitetura

```mermaid
flowchart LR
  UI["React + Vite<br/>(pages, api.js)"] -- "HTTP/JSON + Bearer token" --> C
  subgraph Spring Boot
    C[Controllers] --> S[Services] --> R[Repositories]
    SEC[TokenAuthFilter / SecurityConfig] -.-> C
    S --> CB[CobrancaClient]
  end
  R --> DB[(MongoDB Atlas)]
  CB -. notifica .-> EXT[Sistema de Cobranças]
```

### API REST

| Método | Rota | Perfil |
| :--- | :--- | :--- |
| POST | `/api/auth/login` · `/api/auth/logout` · GET `/api/auth/me` | público / autenticado |
| GET/POST | `/api/semestres` · POST `/api/semestres/{id}/encerrar-matriculas` | leitura: todos · escrita: secretaria |
| GET/POST/PUT/DELETE | `/api/cursos` | leitura: todos · escrita: secretaria |
| GET/POST/PUT/DELETE | `/api/disciplinas?semestreId=` | leitura: todos · escrita: secretaria |
| GET | `/api/disciplinas/{id}/alunos` | professor da disciplina, secretaria |
| GET | `/api/professores/me/disciplinas` | professor |
| GET/POST/DELETE | `/api/alunos` · `/api/professores` | secretaria |
| GET | `/api/matriculas/minhas?semestreId=` | aluno |
| POST/DELETE | `/api/matriculas` · `/api/matriculas/{id}` | aluno |
| POST | `/api/matriculas/confirmar?semestreId=` | aluno (notifica cobranças) |

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK:** versão **25** (Back-end Spring Boot)
* **Apache Maven:** 3.9 ou superior
* **Node.js:** versão LTS (v20.x ou superior) (Front-end React)
* **Gerenciador de Pacotes:** npm ou yarn
* **Conta no MongoDB Atlas** (plano gratuito é suficiente)

---

### 🔑 Variáveis de Ambiente

#### 1 Back-end (Spring Boot)

Configure como **variáveis de ambiente do sistema** (lidas por `application.properties`).

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | Connection string do MongoDB Atlas (incluindo o nome do banco). | `mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/matriculas?retryWrites=true&w=majority` |
| `CORS_ORIGIN` | Origem(ns) do front-end liberadas no CORS (separadas por vírgula). Padrão: `http://localhost:5173`. | `http://localhost:5173` |

#### 2 Front-end (React, Vite)

Crie um arquivo **`.env`** na raiz da pasta `/frontend` (há um `.env.example` pronto) com o prefixo `VITE_`.

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `VITE_API_URL` | URL base do Back-end Spring Boot (sem `/api`). | `http://localhost:8080` |

```
# frontend/.env
VITE_API_URL=http://localhost:8080
```

> 💡 **Segurança:** nunca versione o `.env` nem a connection string do Atlas. Ambos já estão no `.gitignore`.

---

### 📦 Instalação de Dependências

1.  **Clone o Repositório:**

```bash
git clone <URL_DO_SEU_REPOSITÓRIO>
cd sistema-matriculas
```

2.  **Instale as dependências:**

#### Front-end (React)

```bash
cd frontend
cp .env.example .env
npm install
cd ..
```

#### Back-end (Spring Boot)

```bash
cd backend
mvn clean install
cd ..
```

---

### 💾 Inicialização do Banco de Dados (MongoDB Atlas)

1. Crie um cluster gratuito no [MongoDB Atlas](https://www.mongodb.com/atlas).
2. Em **Database Access**, crie um usuário e senha de banco.
3. Em **Network Access**, libere o seu IP (ou `0.0.0.0/0` apenas para testes).
4. Em **Connect → Drivers**, copie a connection string e exporte-a (adicione `/matriculas` antes do `?` para definir o banco):

```bash
# Linux / macOS
export MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/matriculas?retryWrites=true&w=majority"

# Windows (PowerShell)
$env:MONGODB_URI="mongodb+srv://USUARIO:SENHA@cluster0.xxxxx.mongodb.net/matriculas?retryWrites=true&w=majority"
```

5. **Não há migrações:** as coleções são criadas automaticamente. Na primeira execução, o `DataSeeder` popula o banco com dados de demonstração (curso, semestre aberto, 8 disciplinas e os usuários abaixo).

| Login | Senha | Perfil |
| :--- | :--- | :--- |
| `secretaria` | `123456` | Secretaria |
| `professor` | `123456` | Professor |
| `aluno` | `123456` | Aluno |

---

### ⚡ Como Executar a Aplicação
Execute a aplicação em **dois terminais separados**.

#### Terminal 1: Back-end (Spring Boot)

```bash
cd backend
mvn spring-boot:run
```
🚀 *O Back-end estará disponível em **http://localhost:8080**.*

#### Terminal 2: Front-end (React, Vite)

```bash
cd frontend
npm run dev
```
🎨 *O Front-end estará disponível em **http://localhost:5173**.*

---

## 🚀 Deploy

1.  **Build do Projeto:**

```bash
# 1. Front-end (React/Vite) - gera a pasta /dist com arquivos estáticos
cd frontend
npm run build

# 2. Back-end (Spring Boot/Maven) - gera o .jar executável em /target
cd ../backend
mvn clean package
```

2.  **Configuração do Ambiente de Produção:** defina `MONGODB_URI` e `CORS_ORIGIN` (URL pública do front-end) no provedor do back-end; defina `VITE_API_URL` (URL pública da API) antes do build do front-end.

3.  **Execução em Produção:**

```bash
# ☕ Back-end
java -jar backend/target/matriculas-1.0.0.jar

# 🟢 Front-end (arquivos estáticos servidos por um servidor web)
npm install -g serve
serve -s frontend/dist
```

---

## 📂 Estrutura de Pastas

```
.
├── .gitignore                   # 🧹 Ignora arquivos/pastas não versionadas.
├── README.md                    # 📘 Documentação principal do projeto.
│
├── /frontend                    # 📁 Aplicação React + Vite
│   ├── .env.example             # 🧩 Variáveis de ambiente do Front-end.
│   ├── index.html               # 📄 Documento base.
│   ├── vite.config.js           # ⚙️ Configuração do Vite.
│   ├── package.json             # 📦 Dependências e scripts.
│   └── /src                     # 📂 Código-fonte React
│       ├── main.jsx             # 🚪 Ponto de entrada.
│       ├── App.jsx              # 🧭 Sessão do usuário e roteamento por perfil.
│       ├── api.js               # 🔌 Cliente HTTP (token Bearer, tratamento de erros).
│       ├── ui.jsx               # 🧱 Componentes e hooks reutilizáveis.
│       ├── styles.css           # 🎨 Estilos globais.
│       └── /pages               # 📄 Telas
│           ├── Login.jsx        # 🔐 Login.
│           ├── Secretaria.jsx   # 🏛️ Semestres, cursos, disciplinas, professores e alunos.
│           ├── Aluno.jsx        # 🎒 Matrícula, cancelamento e confirmação.
│           └── Professor.jsx    # 👨‍🏫 Disciplinas e alunos matriculados.
│
├── /backend                     # 📁 Aplicação Spring Boot
│   ├── pom.xml                  # 🛠️ Build e dependências (Maven).
│   ├── /src/main/java/com/universidade/matriculas
│   │   ├── MatriculasApplication.java
│   │   ├── /controller          # 🎮 Endpoints REST.
│   │   ├── /service             # ⚙️ Regras de negócio e integração com cobranças.
│   │   ├── /repository          # 🗄️ Repositórios (Spring Data MongoDB).
│   │   ├── /model               # 🧬 Documentos (Usuario, Aluno, Disciplina, Matricula...).
│   │   ├── /dto                 # ✉️ Data Transfer Objects (records).
│   │   ├── /config              # 🔧 Segurança (token, CORS) e seed de dados.
│   │   └── /exception           # 💥 Exceções e handler global.
│   ├── /src/main/resources
│   │   └── application.properties  # ⚙️ Configuração (lê MONGODB_URI).
│   └── /src/test/java           # 🧪 Testes unitários das regras de domínio.
│
└── /docs                        # 📚 Diagramas PlantUML (casos de uso e classes).
```

---

## 🎥 Demonstração

> [!WARNING]
> Substitua os espaços abaixo por prints/GIFs reais do seu protótipo, hospedados no **GitHub Pages** ou em um **CDN**.

### 🌐 Aplicação Web

| Tela | Captura de Tela |
| :---: | :---: |
| **Login** | **Secretaria — Semestres** |
| _Sua captura aqui_ | _Sua captura aqui_ |
| **Secretaria — Currículo** | **Aluno — Matrícula** |
| _Sua captura aqui_ | _Sua captura aqui_ |
| **Professor — Alunos da disciplina** | **Encerramento do período** |
| _Sua captura aqui_ | _Sua captura aqui_ |

### 💻 Exemplo de Saída no Terminal (API)

#### 1. Login (cURL)

```bash
curl -X POST 'http://localhost:8080/api/auth/login' \
     -H 'Content-Type: application/json' \
     -d '{"login":"aluno","senha":"123456"}'
```

**Saída Esperada:**
```json
{
  "token": "3f6c2b0e-9a5d-4c1e-8f0b-2d7a6e1c9b44",
  "id": "665f1c2e8a1b2c3d4e5f6a7b",
  "nome": "Bruno Lima",
  "papel": "ALUNO"
}
```

#### 2. Matrícula numa disciplina

```bash
curl -X POST 'http://localhost:8080/api/matriculas' \
     -H 'Authorization: Bearer <token>' \
     -H 'Content-Type: application/json' \
     -d '{"disciplinaId":"<id-da-disciplina>","tipo":"OBRIGATORIA"}'
```

**Violação de regra (limite de optativas atingido):**
```json
{ "message": "Limite de 2 disciplinas optativas atingido" }
```

#### 3. Notificação ao sistema de cobranças (log do back-end)

```text
[COBRANÇA] Aluno Bruno Lima (2026001) inscrito no semestre 2027/1: 4 disciplina(s), 16 créditos
```

---

## 🧪 Testes

### Testes Unitários
Cobrem as regras de domínio (mínimo de 3 e máximo de 60 alunos, período de matrículas):

```bash
cd backend
mvn test
```
*Ferramenta utilizada: JUnit 5 (via `spring-boot-starter-test`).*

### Testes End-to-End (E2E)
_Não implementados nesta versão._ Sugestão de evolução: Playwright ou Cypress para o fluxo login → matrícula → confirmação.

---

## 🔗 Documentações utilizadas

* 📖 **Front-end:** [React](https://react.dev/reference/react) · [Vite](https://vitejs.dev/config/)
* 📖 **Back-end:** [Spring Boot](https://docs.spring.io/spring-boot/index.html) · [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/) · [Spring Security](https://docs.spring.io/spring-security/reference/)
* 📖 **Banco de dados:** [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
* 📖 **Modelagem:** [Mermaid](https://mermaid.js.org/) · [PlantUML](https://plantuml.com/)
* 📖 **Guia de Estilo:** [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 💼 LinkedIn | 📤 Gmail |
|---------|----------|-----------------|-------------|-----------|
| Seu Nome | <div align="center"><img src="https://joaopauloaramuni.github.io/image/aramunilogo.png" width="70px" height="70px"></div> | <div align="center"><a href="https://github.com/seu-usuario"><img src="https://joaopauloaramuni.github.io/image/github6.png" width="50px" height="50px"></a></div> | <div align="center"><a href="https://www.linkedin.com/in/seu-usuario"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" width="50px" height="50px"></a></div> | <div align="center"><a href="mailto:seu-email@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" width="50px" height="50px"></a></div> |

> [!TIP]
> 💡 **Dica:** escolha uma foto profissional, preferencialmente de rosto, evitando imagens com baixa qualidade, filtros excessivos ou elementos distrativos.

---

## 🤝 Contribuição

1.  Faça um `fork` do projeto.
2.  Crie uma branch para sua feature (`git checkout -b feature/minha-feature`).
3.  Commit suas mudanças (`git commit -m 'feat: adiciona nova funcionalidade X'`) — utilize [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).
4.  Faça o `push` para a branch (`git push origin feature/minha-feature`).
5.  Abra um **Pull Request (PR)**.

---

## 🙏 Agradecimentos

* [**Engenharia de Software PUC Minas**](https://www.instagram.com/engsoftwarepucminas/) - Pelo apoio institucional e estrutura acadêmica.
* [**Prof. Dr. João Paulo Aramuni**](https://github.com/joaopauloaramuni) - Pelos ensinamentos em **Desenvolvimento e Integração de Aplicações Web** e pelo template de documentação.

---

## 📄 Licença

Este projeto é distribuído sob a **Licença MIT**.

---
