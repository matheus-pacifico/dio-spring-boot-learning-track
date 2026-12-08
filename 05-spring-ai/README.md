# DIO Spring Boot - Final Project 05: Spring AI (budgeting)

API inteligente de controle financeiro construída com **Spring Boot** e **Spring AI**, integrando recursos de texto, áudio (Speech-to-Text e Text-to-Speech) e execução de funções reais (*Tool Calling*) sobre uma arquitetura em camadas (DDD + Clean Architecture).

---

## O que o projeto faz

O projeto gerencia transações financeiras por categoria (`GROCERIES`, `PHARMA`, `AUTO`), permitindo:
- **Registrar e consultar transações** via endpoints REST tradicionais;
- **Interagir por voz (`POST /transactions/ai`)**: o cliente envia um arquivo de áudio, o modelo transcreve a fala para texto, interpreta a intenção, executa o caso de uso correspondente no banco de dados e devolve a resposta em áudio (MP3);
- **Interagir por texto (`POST /transactions/ai/text`)**: o cliente envia uma mensagem em linguagem natural (ex: *"Gastei 50 reais na farmácia"* ou *"Quanto gastei em mercado?"*) e a IA executa as ferramentas da aplicação para registrar ou consultar os dados.

---

## Qual melhoria foi implementada

Sobre o projeto base, foram adicionadas duas melhorias práticas:

1. **Novo caso de uso (`GetTotalSpentByCategoryUseCase`)**:
   - Exposta como `@Tool(name = "get-total-spent-by-category")` para que o modelo consiga calcular o total gasto em uma categoria quando o usuário perguntar (ex: *"Quanto gastei na farmácia?"*).
   - Também exposta via REST no endpoint `GET /transactions/{category}/total`.
2. **Novo endpoint de chat por texto (`POST /transactions/ai/text`)**:
   - Permite testar todo o fluxo de *ChatClient* + *Tool Calling* diretamente via JSON (`{"message": "..."}`), sem depender de arquivo de áudio.
3. **Testes unitários (`GetTotalSpentByCategoryUseCaseTest`)**:
   - Validação isolada da soma de transações por categoria e do retorno `0` quando não há registros.

---

## Quais tecnologias foram usadas

- **Java 25** e **Spring Boot 4.0.5**
- **Spring AI (`2.0.0-M4`)** com **OpenAI**
- **Spring Web** (API REST e upload de áudio `multipart/form-data`)
- **Spring Data JPA** + **MySQL** (persistência das transações)
- **Docker Compose** (ambiente local de banco de dados)
- **Gradle** e **JUnit 5 + Mockito** (build e testes)

---

## Como executar a aplicação

1. **Configure a chave da OpenAI**:
   
   ```bash
   export OPENAI_API_KEY="sua_chave_aqui"
   ```
   
2. **Suba a aplicação** (o Spring Boot Docker Compose inicia o MySQL automaticamente se o Docker estiver ativo):
   ```bash
   ./gradlew bootRun
   ```

---

## Como testar o fluxo principal

### 1. Criar uma transação via REST

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{"description": "Compra na farmácia", "amount": 45, "category": "PHARMA"}'
```

### 2. Consultar total gasto por categoria via REST
```bash
curl http://localhost:8080/transactions/PHARMA/total
```

### 3. Interagir com a IA por texto (Tool Calling)

```bash
curl -X POST http://localhost:8080/transactions/ai/text \
  -H "Content-Type: application/json" \
  -d '{"message": "Gastei 120 reais no mercado hoje"}'
curl -X POST http://localhost:8080/transactions/ai/text \
  -H "Content-Type: application/json" \
  -d '{"message": "Quanto gastei na categoria PHARMA?"}'
```

### 4. Interagir com a IA por áudio (Speech-to-Text + Tool Calling + Text-to-Speech)

```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@src/test/resources/audio/recording-1.m4a" \
  --output resposta.mp3
```

---

## O que foi aprendido durante o desafio

- Como integrar **Spring AI** (`TranscriptionModel`, `ChatClient` e `TextToSpeechModel`) mantendo os limites da arquitetura em camadas (domínio e casos de uso desacoplados da infraestrutura).
- Como expor casos de uso reais da aplicação como ferramentas para a IA usando `@Tool` e `@ToolParam`, permitindo que o modelo decida quando persistir, listar ou somar transações.
- Como estruturar testes unitários isolados para casos de uso sem depender de chamadas externas à API da OpenAI.