# Percepta API

Back-end do Percepta, app de imagem pessoal que analisa a foto do usuário
(roupa e postura) e devolve um feedback de acordo com o **contexto** e o
**objetivo** escolhidos. Construído com Kotlin, Spring Boot, Spring Data
MongoDB e Gradle.

O contrato dos endpoints (o que o app envia e recebe) está em [`docs.md`](docs.md).
As orientações para configurar a integração real com Groq estão em [`docs-groq.md`](docs-groq.md).

## Pré-requisitos

- Git
- Java JDK 17 ou superior
- MongoDB local ou uma conta no [MongoDB Atlas](https://www.mongodb.com/atlas)
- [Postman](https://www.postman.com/downloads/) (ou similar) para testar as rotas

O projeto inclui o Gradle Wrapper, então não é preciso instalar o Gradle.

## 1. Clonar o projeto

```bash
git clone https://github.com/Percepta-app/Back.git
cd Back
```

## 2. Configurar o MongoDB

A conexão é lida do arquivo `.env`, na raiz do projeto (onde ficam o
`build.gradle.kts` e este README). Copie o exemplo:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

**Linux/macOS:**

```bash
cp .env.example .env
```

Para MongoDB local, o conteúdo fica assim:

```env
spring.mongodb.uri=mongodb://localhost:27017/percepta
```

Para o Atlas, troque pela connection string do seu cluster (e libere o seu IP
em **Network Access**):

```env
spring.mongodb.uri=mongodb+srv://usuario:senha@cluster.mongodb.net/percepta
```

O `.env` é ignorado pelo Git. Nunca envie a URI real para o GitHub.

## 3. Executar a aplicação

**Pelo terminal:**

```bash
./gradlew bootRun        # Linux/macOS
.\gradlew.bat bootRun    # Windows PowerShell
```

**Pelo Android Studio / IntelliJ:** abra a pasta do projeto, aguarde o Gradle
sincronizar e rode a função `main` em `PerceptaApplication.kt`.

A API sobe em `http://localhost:8080`. Para parar, use `Ctrl+C`.

## 4. Seed (dados iniciais)

Ao iniciar, a aplicação cria automaticamente os catálogos abaixo. Não existe
comando separado: o `ContextoObjetivoSeed` roda a cada inicialização e só insere o que
ainda não existe, então pode subir quantas vezes quiser sem duplicar.

| Contextos    | Objetivos          |
|--------------|--------------------|
| profissional | confianca          |
| academico    | profissionalismo   |
|              | criatividade       |

Para conferir no `mongosh`:

```js
use percepta
db.contextos.find()
db.objetivos.find()
```

## 5. Testar com o Postman

Mantenha a aplicação rodando e use `http://localhost:8080` como base.
Exemplo, listar os objetivos:

- Método: `GET`
- URL: `http://localhost:8080/api/objetivos`
- Resposta esperada: `200 OK` com os 3 objetivos do seed

Todas as rotas, com exemplos de requisição e resposta, estão em
[`docs.md`](docs.md).

## 6. Testes automatizados

```bash
./gradlew test        # Linux/macOS
.\gradlew.bat test    # Windows PowerShell
```

O teste de contexto sobe a aplicação inteira, então o **MongoDB precisa estar
rodando** para os testes passarem.

Para só compilar: `./gradlew build`.

## Estrutura principal

```text
src/main/kotlin/com/example/Percepta/
├── config/       # DataSeeder (carga inicial)
├── controller/   # Endpoints HTTP
├── dto/          # Objetos de entrada e saída
├── exception/    # Erros e tratamento padronizado (404, 400)
├── model/        # Documentos do MongoDB
├── repository/   # Acesso ao banco
└── service/      # Regras de negócio
src/test/         # Testes automatizados
```

Fluxo básico de uma requisição: `controller` → `service` → `repository` → MongoDB.
O controller só recebe e responde, o service tem as regras, o repository fala
com o banco.