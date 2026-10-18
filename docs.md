# Fluxo inicial do projeto

Este exemplo implementa um CRUD simples de tarefas para mostrar o fluxo:

**DTO -> Model -> Repository -> RepositoryImpl -> Service -> Controller -> Exceptions -> Teste**

## 1. Estrutura de pastas

```text
task/
├── controller/TaskControllerExample.kt
├── dto/TaskRequestExample.kt
├── dto/TaskResponseExample.kt
├── exception/TaskNotFoundExceptionExample.kt
├── model/TaskExample.kt
├── repository/TaskRepositoryExample.kt
├── repository/TaskMongoRepositoryExample.kt
├── repository/TaskRepositoryImplExample.kt
├── service/TaskServiceExample.kt
└── service/TaskServiceImplExample.kt
exception/
└── GlobalExceptionHandler.kt
```

## 2. O papel de cada camada

1. **DTO**: define o formato que entra e sai da API. `TaskRequestExample` recebe dados e valida o título; `TaskResponseExample` evita expor diretamente o model.
2. **Model**: representa o documento salvo no MongoDB. `@Document("tasks")` define a coleção.
3. **Repository**: `TaskRepositoryExample` é a interface usada pelo service. `TaskMongoRepositoryExample` estende `MongoRepository`, que já fornece `findAll`, `findById`, `save` e `deleteById`.
4. **RepositoryImpl**: implementa a interface da aplicação e delega a persistência para o Spring Data.
5. **Service**: contém as regras de negócio e transforma model em response. `@Service` registra a classe como componente do Spring.
6. **Controller**: expõe HTTP. `@RestController`, `@GetMapping`, `@PostMapping` e `@DeleteMapping` conectam as rotas ao service.
7. **Exceptions**: `TaskNotFoundExceptionExample` representa um erro de negócio. `@RestControllerAdvice` converte exceções em respostas HTTP padronizadas.

O Spring encontra e injeta as classes pelo construtor. Por isso `TaskControllerExample` recebe `TaskServiceExample`, e `TaskServiceImplExample` recebe `TaskRepositoryExample`.

## 3. Configurar o MongoDB

No arquivo `.env`, configure a URI do MongoDB:

```properties
spring.mongodb.uri=mongodb+srv://usuario:senha@cluster.mongodb.net/percepta
```

Para começar, copie `.env.example` para `.env` na raiz do projeto e substitua
os valores de exemplo. O arquivo `.env` é ignorado pelo Git e não deve ser
versionado.

O projeto importa esse arquivo automaticamente por meio de
`spring.config.import=optional:file:./.env[.properties]`.

## 4. Testar com Postman

Com a aplicação rodando em `http://localhost:8080`:

### Criar tarefa

`POST http://localhost:8080/api/tasks`

Body, selecionando **raw / JSON**:

```json
{
  "title": "Estudar Spring",
  "description": "Entender as anotações básicas"
}
```

Resposta esperada: `201 Created`.

### Listar tarefas

`GET http://localhost:8080/api/tasks`

Resposta esperada: `200 OK`.

### Buscar uma tarefa

`GET http://localhost:8080/api/tasks/{id}`

Resposta esperada: `200 OK`. Para um id inexistente, a resposta é `404 Not Found`:

```json
{
  "message": "Task with id 'id-inexistente' was not found",
  "errors": []
}
```

### Excluir uma tarefa

`DELETE http://localhost:8080/api/tasks/{id}`

Resposta esperada: `204 No Content`.

### Validar erro de entrada

Envie um `POST` sem `title`:

```json
{
  "description": "Sem título"
}
```

Resposta esperada: `400 Bad Request`.

## 5. Testes automatizados

`TaskServiceImplExampleTest` testa a regra de criação e o erro de tarefa inexistente sem acessar o MongoDB:

```powershell
.\gradlew.bat test
```

O Postman testa a aplicação de ponta a ponta manualmente; o teste automatizado testa uma camada isolada. Os dois tipos são úteis e têm objetivos diferentes.
