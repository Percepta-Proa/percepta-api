# Percepta — API

API da Percepta, responsável por atender o aplicativo Android, gerenciar os dados do projeto e realizar análises com apoio de inteligência artificial.

## Funcionalidades

- Gerenciamento de usuários, contextos e objetivos.
- Recebimento de imagens e criação de análises.
- Consulta de resultados de análise.
- Gerenciamento de missões.
- Persistência dos dados no MongoDB.

## Tecnologias

- Kotlin
- Spring Boot
- MongoDB
- Groq (inteligência artificial)

## Pré-requisitos

- JDK na versão exigida pelo projeto.
- MongoDB local ou uma instância acessível.
- Chave de API da Groq para realizar análises com IA.

## Configuração e execução

1. Na raiz do projeto, configure a conexão do MongoDB nas configurações da aplicação.
2. Defina a chave da Groq na propriedade `groq.api.key`. Por exemplo, em `application.properties`:

   ```properties
   groq.api.key=${GROQ_API_KEY}
   ```

3. Defina a variável `GROQ_API_KEY` no ambiente, sem salvar a chave no repositório. Se for usar MongoDB com URI, configure a propriedade `spring.data.mongodb.uri` conforme o ambiente.
4. Inicie a API com o Gradle Wrapper, se estiver disponível:

   ```bash
   ./gradlew bootRun
   ```

   No Windows, use `gradlew.bat bootRun`. Também é possível executar a classe `PerceptaApplication` pela IDE.

A porta e demais opções de execução são as definidas nas configurações do projeto. Aguarde a mensagem de inicialização do Spring Boot antes de conectar o aplicativo Android.
