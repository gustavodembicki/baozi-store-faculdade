# Baozi Store API - Gustavo Felipe Dembicki RU 4585299

API REST (Spring Boot 3, Java 21, JPA, H2 em arquivo) para clientes, produtos e pedidos da Baozi Store.

## Requisitos

- Java 21 (JDK)
- Maven 3.9+

Exemplo de instalação no WSL2 - Ubuntu 24.04 com Homebrew:

```bash
brew install openjdk@21 maven
export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

# Reinicie o terminal
java -version && mvn -v
```

## Como subir

```bash
# modo desenvolvimento
mvn spring-boot:run

# ou gerar o jar e executar
mvn clean package
java -jar target/baozi-store-0.0.1-SNAPSHOT.jar
```

API em `http://localhost:8080`. Os dados ficam em `./data/baozidb` (H2 em arquivo,
criado automaticamente). Console H2 em `/h2-console` (JDBC URL
`jdbc:h2:file:./data/baozidb`, usuário `sa`, senha vazia).

## Arquitetura

Arquitetura em camadas, com cada pacote de `com.baozi.store` tendo uma única
responsabilidade:

```mermaid
flowchart LR
    Cliente[Cliente HTTP] -->|JSON| Controller
    Controller -->|Request DTO| Service
    Service -->|Response DTO| Controller
    Service --> Repository
    Repository --> Model[(Entidades JPA / H2)]
    Controller -.erros.-> Exception[GlobalExceptionHandler]
```


Decisões principais:

- As entidades nunca são expostas diretamente na API, então mudar o banco não
  muda o contrato JSON.
- A integridade entre pedidos, clientes e produtos é garantida pelo banco
  (chaves estrangeiras), além das validações no `service`.
- `spring.jpa.open-in-view=false`: nenhuma consulta ao banco acontece fora da
  camada de serviço.

Respostas de erro:

| Situação | Status | Corpo |
|---|---|---|
| Campo inválido | 400 | `{"campo": "mensagem"}` |
| JSON malformado ou ID não numérico | 400 | `{"erro": "..."}` |
| Regra de negócio violada | 400 | `{"erro": "..."}` |
| Recurso inexistente | 404 | `{"erro": "..."}` |

## Endpoints

Para cada recurso (`/clientes`, `/produtos`, `/pedidos`):

| Método | Rota | Descrição |
|---|---|---|
| POST | `/{recurso}` | criar (201) |
| GET | `/{recurso}/{id}` | consultar por ID (404 se não existir) |
| GET | `/{recurso}` | listar todos |
| PUT | `/{recurso}/{id}` | atualizar (opcional) |
| DELETE | `/{recurso}/{id}` | apagar (204) |

## Exemplos

```bash
curl -X POST localhost:8080/clientes -H 'Content-Type: application/json' \
  -d '{"nome":"Maria","clienteDesde":"2025-01-10"}'

curl -X POST localhost:8080/produtos -H 'Content-Type: application/json' \
  -d '{"nome":"Baozi de carne","preco":8.50,"estoque":true}'

curl -X POST localhost:8080/pedidos -H 'Content-Type: application/json' \
  -d '{"clienteId":1,"produtoId":1,"quantidade":3}'
```

## Regras

- Pedido exige cliente e produto existentes (404 caso contrário) e produto com `estoque=true` (400 caso contrário).
- `quantidade` mínima 1; `preco` maior que zero; `nome` obrigatório.
- `clienteDesde` assume a data de hoje quando omitido.
- Cliente ou produto com pedidos não pode ser apagado (400).
