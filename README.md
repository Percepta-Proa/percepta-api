# Percepta API

API REST de exemplo para gerenciamento de tarefas, construída com Kotlin,
Spring Boot, Spring Data MongoDB e Gradle.

## Pré-requisitos

Antes de começar, instale:

- Git;
- Java JDK 17 ou superior;
- MongoDB local ou uma conta no [MongoDB Atlas](https://www.mongodb.com/atlas);
- o [Postman](https://www.postman.com/downloads/) para fazer requisições HTTP.

Confirme as instalações:

```bash
git --version
java -version
```

O projeto inclui o Gradle Wrapper, portanto não é necessário instalar o
Gradle separadamente.

## 1. Clonar o projeto

```bash
git clone https://github.com/Percepta-app/Back.git
cd Back
```

No Windows PowerShell, os comandos são os mesmos. Se o repositório já estiver
clonado, apenas entre na pasta do projeto:

```powershell
cd caminho\para\Back
```

## 2. Configurar o MongoDB

A aplicação lê a conexão pela variável `PERCEPTA_MONGODB_URI`, armazenada no arquivo
local `.env`. A URI deve apontar para um banco chamado `percepta`; a coleção
`tasks` é criada e usada pelo Spring Data MongoDB.

### Criar o arquivo `.env`

Na raiz do projeto, onde estão `build.gradle.kts` e `README.md`, copie o
arquivo de exemplo:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

**Linux/macOS:**

```bash
cp .env.example .env
```

Depois, abra o arquivo `.env` e informe a URI do seu banco. Para MongoDB local,
o conteúdo pode permanecer assim:

```env
spring.data.mongodb.uri=mongodb://localhost:27017/percepta
```

O arquivo `.env` é ignorado pelo Git e não deve ser enviado para o GitHub.

### MongoDB local

Inicie o serviço do MongoDB. Não é necessário configurar variáveis no
terminal: o projeto usará automaticamente a URI definida no arquivo `.env`.

### MongoDB Atlas

1. Crie um cluster e um usuário de banco de dados no Atlas.
2. Em **Network Access**, permita o IP da máquina que executará a API.
3. No arquivo `.env`, substitua a URI de exemplo pela connection string do Atlas:

```env
spring.data.mongodb.uri=mongodb+srv://usuario:senha@cluster.mongodb.net/percepta
```

Não versione a URI real nem compartilhe credenciais. No Atlas, configure
também o acesso da máquina em **Network Access**.

## 3. Executar a aplicação

Há duas formas de iniciar a aplicação.

### Opção A: pelo terminal

Use o wrapper incluído no projeto:

**Windows PowerShell:**

```powershell
.\gradlew.bat bootRun
```

**Linux/macOS:**

```bash
./gradlew bootRun
```

Quando a inicialização terminar, a API estará disponível em
`http://localhost:8080`. Para interromper a aplicação, pressione `Ctrl+C`.

### Opção B: pela interface do Android Studio

1. Abra o Android Studio e selecione **Open**.
2. Escolha a pasta clonada do projeto, a que contém `build.gradle.kts`.
3. Aguarde o Android Studio sincronizar o Gradle e terminar de indexar os
   arquivos.
4. Abra `src/main/kotlin/com/example/Percepta/PerceptaApplication.kt`.
5. Clique no botão verde de execução (triângulo) ao lado da função `main` e
   selecione **Run 'PerceptaApplicationKt'**.

O Android Studio também carregará o mesmo arquivo `.env` ao executar o projeto
pelo botão verde, portanto não é necessário preencher **Environment variables**
na configuração de execução.

## 4. Testar a API com Postman

Instale o [Postman](https://www.postman.com/downloads/) e mantenha a aplicação
rodando. Crie uma requisição para cada operação abaixo. Em todas elas, use
`http://localhost:8080` como endereço base.

### Criar uma tarefa

- Método: `POST`
- URL: `http://localhost:8080/api/tasks`
- Em **Body > raw**, selecione **JSON** e informe:

```json
{
  "title": "Estudar Spring",
  "description": "Revisar as anotações básicas"
}
```

O Postman deve enviar o header `Content-Type: application/json`. A resposta
esperada é `201 Created`. Guarde o `id` retornado para testar as próximas
operações.

### Listar tarefas

- Método: `GET`
- URL: `http://localhost:8080/api/tasks`
- Resposta esperada: `200 OK`.

### Buscar uma tarefa

- Método: `GET`
- URL: `http://localhost:8080/api/tasks/<id>`

Troque `<id>` pelo valor retornado ao criar a tarefa. Para um identificador
inexistente, a resposta esperada é `404 Not Found`.

### Excluir uma tarefa

- Método: `DELETE`
- URL: `http://localhost:8080/api/tasks/<id>`
- Resposta esperada: `204 No Content`.

### Verificar validação

Envie um `POST` sem o campo `title`, usando o mesmo endereço de criação:

```json
{
  "description": "Tarefa sem título"
}
```

A resposta esperada é `400 Bad Request`, pois `title` é obrigatório.

## 5. Executar os testes automatizados

Os testes unitários podem ser executados sem acessar o MongoDB:

**Windows:**

```powershell
.\gradlew.bat test
```

**Linux/macOS:**

```bash
./gradlew test
```

Para compilar sem executar a aplicação:

```bash
./gradlew build
```

No Windows, use `.\gradlew.bat build`.

## Estrutura principal

```text
src/
â”œâ”€â”€ main/kotlin/com/example/Percepta/
â”‚   â”œâ”€â”€ exception/       # Tratamento padronizado de erros
â”‚   â””â”€â”€ task/
â”‚       â”œâ”€â”€ controller/  # Endpoints HTTP
â”‚       â”œâ”€â”€ dto/         # Objetos de entrada e saÃ­da
â”‚       â”œâ”€â”€ model/       # Documento da tarefa no MongoDB
â”‚       â”œâ”€â”€ repository/  # PersistÃªncia
â”‚       â””â”€â”€ service/     # Regras de negÃ³cio
â””â”€â”€ test/                # Testes automatizados
```

Para uma explicação detalhada do fluxo entre as camadas, consulte
[`docs.md`](docs.md).
