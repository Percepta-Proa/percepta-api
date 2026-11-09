# Contrato da API Percepta

Este documento diz **o que o app envia e o que a API devolve**, para o back e
o front andarem em paralelo. Se algo mudar aqui, o front precisa revisar.

- Base local: `http://localhost:8080`
- Formato: JSON (exceto o envio da foto, que é `multipart/form-data`)
- Enums sempre em **MAIÚSCULAS**
- Notas são inteiros de **0 a 100**, ou `null` quando não há informação suficiente
- A foto **nunca é salva nem aparece em logs**

---

## Resumo das rotas

| Método | Rota                                | Para quê                              |
|--------|-------------------------------------|---------------------------------------|
| GET    | `/api/contextos`                    | Listar contextos ativos               |
| GET    | `/api/objetivos`                    | Listar objetivos ativos               |
| POST   | `/api/analises`                     | Enviar a foto e receber a análise     |
| POST   | `/api/analises/{analiseId}/missoes` | Gerar 3 missões a partir de uma análise |
| GET    | `/api/analises/{analiseId}/missoes` | Listar as missões de uma análise      |
| PATCH  | `/api/missoes/{id}/concluir`        | Marcar uma missão como concluída      |

---

## 1. Catálogos

### GET `/api/contextos`

**200 OK**

```json
[
  { "id": "a1b2c3", "nome": "Profissional", "codigo": "profissional" },
  { "id": "d4e5f6", "nome": "Social", "codigo": "social" },
  { "id": "g7h8i9", "nome": "Acadêmico", "codigo": "academico" }
]
```

### GET `/api/objetivos`

**200 OK**

```json
[
  { "id": "j1k2l3", "nome": "Confiança", "codigo": "confianca" },
  { "id": "m4n5o6", "nome": "Profissionalismo", "codigo": "profissionalismo" },
  { "id": "p7q8r9", "nome": "Criatividade", "codigo": "criatividade" }
]
```

O app usa o `id` para enviar a análise e o `nome` para mostrar na tela.

---

## 2. Análise

### POST `/api/analises`

`Content-Type: multipart/form-data`

| Campo        | Tipo   | Obrigatório | Descrição                                   |
|--------------|--------|-------------|---------------------------------------------|
| `objetivoId` | texto  | sim         | `id` de um objetivo                         |
| `contextoId` | texto  | sim         | `id` de um contexto                         |
| `foto`       | arquivo| sim         | JPEG, PNG ou WebP, até 5 MB                 |

> Tipos aceitos e tamanho máximo são definidos na validação da foto (task 06).
> Os valores acima são o padrão proposto.

#### 200 OK: foto utilizável

```json
{
  "id": "an_001",
  "contextoId": "a1b2c3",
  "objetivoId": "j1k2l3",
  "fotoUtilizavel": true,
  "motivoSeNao": null,
  "roupa": {
    "confianca": 78,
    "profissionalismo": 64,
    "criatividade": 85,
    "versatilidade": 70
  },
  "postura": {
    "confianca": 55,
    "profissionalismo": 60,
    "criatividade": null
  },
  "compatibilidade": 72,
  "feedback": "Sua roupa já está perto do objetivo. A postura pode ficar mais aberta.",
  "estadoPrincipal": "CONFIANCA",
  "situacaoObjetivo": {
    "roupa": "PERTO",
    "postura": "A_CAMINHO"
  }
}
```

#### 200 OK: foto inutilizável

A resposta é `200`, não erro. O app mostra o motivo e deixa o usuário enviar outra foto.

```json
{
  "id": "an_002",
  "contextoId": "a1b2c3",
  "objetivoId": "j1k2l3",
  "fotoUtilizavel": false,
  "motivoSeNao": "A foto está muito escura para avaliar a roupa e a postura.",
  "roupa": null,
  "postura": null,
  "compatibilidade": null,
  "feedback": null,
  "estadoPrincipal": "OUTRO",
  "situacaoObjetivo": null
}
```

### Campos da resposta

| Campo              | Tipo                  | Descrição |
|--------------------|-----------------------|-----------|
| `id`               | texto                 | Identificador da análise (usado para gerar missões) |
| `contextoId`, `objetivoId` | texto         | O que foi escolhido no envio |
| `fotoUtilizavel`   | boolean               | `false` se a IA não conseguiu avaliar a foto |
| `motivoSeNao`      | texto ou `null`       | Preenchido só quando `fotoUtilizavel = false` |
| `roupa`            | objeto ou `null`      | Notas da roupa (inclui `versatilidade`) |
| `postura`          | objeto ou `null`      | Notas da postura (sem `versatilidade`) |
| `compatibilidade`  | nota 0–100 ou `null`  | Quanto a imagem combina com o contexto escolhido |
| `feedback`         | texto ou `null`       | Texto curto em português do Brasil sobre estar perto ou longe do objetivo |
| `estadoPrincipal`  | enum                  | `CONFIANCA`, `PROFISSIONALISMO`, `CRIATIVIDADE` ou `OUTRO` |
| `situacaoObjetivo` | objeto ou `null`      | Situação de `roupa` e `postura` em relação ao objetivo |

**Notas** (`confianca`, `profissionalismo`, `criatividade`, `versatilidade`):
inteiro de 0 a 100 ou `null`. `null` significa "sem informação suficiente" e o app deve mostrar isso, não zero.

**`situacaoObjetivo`** (por dimensão): `LONGE`, `A_CAMINHO`, `PERTO` ou `null` (sem informação).

**`estadoPrincipal`**: é o objetivo com a maior média entre roupa e postura
(ignorando `null`), desde que a média seja 41 ou mais e não haja empate. Caso
contrário, é `OUTRO`. Em foto inutilizável também é `OUTRO`.

**Regra importante:** o objetivo escolhido **não altera as notas**. A mesma foto
com objetivos diferentes tem as mesmas notas; só muda o `feedback` e a
`situacaoObjetivo`.

---

## 3. Missões

Uma missão é uma tarefa pequena e de baixo custo para o usuário se aproximar do
objetivo, focada na dimensão mais distante dele.

### Objeto Missão

```json
{
  "id": "ms_001",
  "analiseId": "an_001",
  "titulo": "Abra os ombros",
  "descricao": "Pratique ficar com os ombros relaxados e para trás por 1 minuto.",
  "orientacaoPratica": "Faça isso em frente ao espelho antes de sair de casa.",
  "concluida": false,
  "concluidaEm": null
}
```

Limites: `titulo` até 60 caracteres; `descricao` e `orientacaoPratica` até 240.

### POST `/api/analises/{analiseId}/missoes`

Gera 3 missões a partir da análise. Não tem corpo.

- **201 Created**: lista com 3 missões
- **404**: análise não encontrada
- **422**: a análise não tem foto utilizável (não há o que melhorar)

```json
[
  { "id": "ms_001", "analiseId": "an_001", "titulo": "...", "descricao": "...", "orientacaoPratica": "...", "concluida": false, "concluidaEm": null },
  { "id": "ms_002", "analiseId": "an_001", "titulo": "...", "descricao": "...", "orientacaoPratica": "...", "concluida": false, "concluidaEm": null },
  { "id": "ms_003", "analiseId": "an_001", "titulo": "...", "descricao": "...", "orientacaoPratica": "...", "concluida": false, "concluidaEm": null }
]
```

### GET `/api/analises/{analiseId}/missoes`

- **200 OK**: lista de missões (vazia se ainda não foram geradas)
- **404**: análise não encontrada

### PATCH `/api/missoes/{id}/concluir`

Marca a missão como concluída. Não tem corpo.

- **200 OK**: a missão atualizada (`concluida: true` e `concluidaEm` preenchido)
- **404**: missão não encontrada

---

## 4. Erros

Todo erro tem o mesmo formato:

```json
{
  "message": "Objetivo não encontrado",
  "errors": []
}
```

`errors` traz a lista de mensagens quando há mais de uma (ex.: validação).

| Código | Quando acontece |
|--------|-----------------|
| 400 | Campo obrigatório faltando ou vazio (`objetivoId`, `contextoId`, `foto`) |
| 404 | Objetivo, contexto, análise ou missão não existe |
| 413 | Foto maior que o limite |
| 415 | Tipo de arquivo não aceito (não é JPEG, PNG ou WebP) |
| 422 | Gerar missões de uma análise sem foto utilizável |
| 502 | A IA respondeu algo inválido ou falhou depois das tentativas |
| 503 | A IA está indisponível no momento |

---

## 5. Testando no Postman

**Enviar uma análise:**

1. Método `POST`, URL `http://localhost:8080/api/analises`
2. Em **Body**, escolha **form-data**
3. Adicione `objetivoId` (texto), `contextoId` (texto) e `foto` (troque o tipo da chave para **File**)
4. Pegue os ids no `GET /api/objetivos` e `GET /api/contextos`

Enquanto a IA real não está ligada, a API responde com uma análise de mentira
(Stub), no mesmo formato descrito acima. Para simular uma foto inutilizável,
configure `percepta.ia.stub.foto-utilizavel=false` no `.env`; o padrão é `true`.