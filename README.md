# Explorando Padrões de Projetos na Prática com Java

Repositório com as implementações dos padrões de projeto explorados no Lab "Explorando Padrões de Projetos na Prática com Java", evoluído a partir do projeto base do curso (DIO) com a adição de novos padrões e melhorias.

## Padrões de Projeto aplicados

| Padrão | Onde está | O que resolve |
|---|---|---|
| **Singleton** | `ClienteServiceImpl`, `CachedViaCepService` (via `@Service`) | O Spring garante uma única instância gerenciada no contexto da aplicação. |
| **Strategy** | `ClienteService` (interface) + `ClienteServiceImpl` | Permite trocar/estender a implementação da lógica de negócio sem alterar quem a utiliza (o Controller). |
| **Facade** | `ClienteRestController` | Expõe uma interface simples (API REST) escondendo a complexidade da integração entre banco H2 e API ViaCEP. |
| **Chain of Responsibility** | `validation/ClienteValidator`, `NomeValidator`, `CepValidator` | Valida um `Cliente` em etapas encadeadas (nome, depois CEP) antes de persistir; cada validador decide se aprova e repassa, ou rejeita lançando `ValidationException`. |
| **Observer** | `event/ClienteEvent`, `event/ClienteAuditListener` | `ClienteServiceImpl` (Subject) publica eventos a cada inserção/atualização/remoção; `ClienteAuditListener` (Observer) reage logando a operação, sem acoplamento entre as duas classes. |
| **Decorator** | `service/decorator/CachedViaCepService` | Envolve o client Feign `ViaCepService` adicionando cache em memória por CEP, sem alterar a interface original nem o client gerado pelo Feign. |

## Tratamento de erros

Um `@RestControllerAdvice` (`exception/RestExceptionHandler`) centraliza as respostas de erro:
- `404 Not Found` quando o cliente não existe (`ClienteNotFoundException`).
- `400 Bad Request` quando a validação falha (`ValidationException`), com a mensagem específica da regra violada.

## Testes

`ClienteServiceImplTest` cobre, com Mockito:
- Inserção de cliente válido e disparo do evento (Observer).
- Rejeição por nome inválido e por CEP inválido (Chain of Responsibility).
- Erro 404 ao buscar cliente inexistente.
- Reuso de endereço já cadastrado, sem nova chamada ao ViaCEP.

## Como executar

```bash
mvn spring-boot:run
```

A API estará disponível em `http://localhost:8080/clientes`, com Swagger UI em `http://localhost:8080/swagger-ui.html`.

## Créditos

Projeto base criado por [@falvojr](https://github.com/falvojr) para a Digital Innovation One (DIO), evoluído com padrões e melhorias adicionais como parte do desafio de conclusão do curso "Design Patterns com Java: Dos Clássicos (GoF) ao Spring Framework".
