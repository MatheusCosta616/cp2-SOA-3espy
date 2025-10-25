# SisHotel - Sistema de Reserva de Hotel

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9.11-blue.svg)](https://maven.apache.org/)

API REST para gestão completa de reservas de hotel, incluindo cadastro de hóspedes e quartos, criação de reservas, check-in, check-out e cancelamento, desenvolvida para o **CP2 - FIAP 3ESPY 2025**.

---
## IMPORTANTE
antes de rodar a aplicacação execute

```bash
docker run -d --name sishotel-mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=sishotel -e MYSQL_USER=sishotel -e MYSQL_PASSWORD=sishotelpass -p 3306:3306 -v sishotel_mysql_data:/var/lib/mysql --restart unless-stopped mysql:8.0
```
---

## 👥 GRUPO

- Caíque Walter Silva - RM550693
- Carlos Eduardo Caramante Ribeiro – RM552159
- Felipe Heilmann Marques – RM551026
- Guilherme Nobre Bernardo - RM98604
- Matheus José de Lima Costa - RM551157

---

## 📋 Sumário

- [Visão Geral](#-visão-geral)
- [Tecnologias](#-tecnologias)
- [Arquitetura](#-arquitetura)
- [Modelo de Dados](#-modelo-de-dados)
- [Regras de Negócio](#-regras-de-negócio)
- [Como Executar](#-como-executar)
- [Endpoints da API](#-endpoints-da-api)
- [Exemplos de Uso](#-exemplos-de-uso)
- [Swagger/OpenAPI](#-swaggeropenapi)
- [Decisões de Arquitetura (ADRs)](#-decisões-de-arquitetura-adrs)
- [Tratamento de Erros](#-tratamento-de-erros)

---

## 🎯 Visão Geral

Este projeto implementa uma **API REST** para gerenciamento de reservas de hotel com os seguintes recursos:

### Funcionalidades Principais

- ✅ **CRUD de Hóspedes**: cadastro, consulta, atualização e remoção
- ✅ **CRUD de Quartos**: cadastro, consulta, atualização e desativação (soft delete)
- ✅ **Gestão de Reservas**: 
  - Criar reservas com validação de disponibilidade
  - Check-in com validação de data e estado
  - Check-out com cálculo automático de valor final
  - Cancelamento de reservas (apenas antes do check-in)
- ✅ **Validações Completas**: 
  - Datas válidas e sem sobreposição
  - Capacidade do quarto
  - Máquina de estados (FSM) para reservas
  - Janela de check-in
- ✅ **Documentação OpenAPI/Swagger**: UI interativa em `/swagger-ui.html`

---

## 🛠 Tecnologias

| Tecnologia | Versão | Descrição |
|------------|--------|-----------|
| **Java** | 21 | Linguagem de programação |
| **Spring Boot** | 3.5.0 | Framework web |
| **Spring Data JPA** | 3.5.0 | Persistência e ORM |
| **Hibernate** | 6.6.15 | ORM para JPA |
| **MySQL** | 8.0 | Banco de dados (produção) |
| **H2** | 2.3.x | Banco de dados em memória (testes) |
| **Liquibase** | 10.0.0 | Migrations versionadas |
| **SpringDoc OpenAPI** | 2.7.0 | Documentação Swagger |
| **Jakarta Bean Validation** | 3.x | Validação de dados |
| **Maven** | 3.9.11 | Gerenciamento de dependências |

---

## 🏗 Arquitetura

O projeto segue **arquitetura em 3 camadas (MVC)** com separação clara de responsabilidades:

```
┌─────────────────────────────────────────────┐
│          CAMADA DE APRESENTAÇÃO             │
│      (Controllers - REST Endpoints)         │
│  • GuestController                          │
│  • RoomController                           │
│  • ReservationController                    │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│       CAMADA DE NEGÓCIO (Services)          │
│  • GuestService                             │
│  • RoomService                              │
│  • ReservationService (regras FSM)          │
│  • Validações: datas, capacidade, overlap   │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│     CAMADA DE PERSISTÊNCIA (Repositories)   │
│  • GuestRepository                          │
│  • RoomRepository                           │
│  • ReservationRepository                    │
│  • Spring Data JPA + Hibernate              │
└──────────────────┬──────────────────────────┘
                   │
              ┌────▼────┐
              │  MySQL  │
              └─────────┘
```

### Componentes

- **DTOs**: Transferência de dados (entrada/saída) com validações
- **Entities**: Modelos de domínio (JPA)
- **Exceptions**: Tratamento centralizado de erros
- **Repositories**: Acesso a dados via Spring Data JPA
- **Services**: Lógica de negócio e orquestração
- **Controllers**: Exposição de endpoints REST

---

## 📊 Modelo de Dados

### Diagrama ER

```
┌──────────────┐        ┌──────────────┐        ┌──────────────┐
│    guests    │        │ reservations │        │    rooms     │
├──────────────┤        ├──────────────┤        ├──────────────┤
│ id (PK)      │◄───────┤ guest_id (FK)│        │ id (PK)      │
│ full_name    │        │ room_id (FK) ├───────►│ number (UK)  │
│ document (UK)│        │ checkin_exp  │        │ type         │
│ email (UK)   │        │ checkout_exp │        │ capacity     │
│ phone        │        │ checkin_at   │        │ price/night  │
│ created_at   │        │ checkout_at  │        │ status       │
└──────────────┘        │ status       │        └──────────────┘
                        │ estimated_amt│
                        │ final_amount │
                        │ created_at   │
                        │ updated_at   │
                        └──────────────┘
```

### Scripts SQL

Os scripts de migração e seed estão em:
- `src/main/resources/db/changelog/db.changelog-master.xml` - Master changelog
- `src/main/resources/db/changelog/changes/001-initial-schema.xml` - Criação de tabelas
- `src/main/resources/db/changelog/changes/002-seed-data.xml` - Dados iniciais

**IDs**: UUID em formato String (CHAR(36)) para portabilidade entre bancos.

**Observação**: O projeto usa **Liquibase** para versionamento de migrations (migrado do Flyway).

---

## 📐 Regras de Negócio

### 1️⃣ Validação de Datas
- ✅ `checkoutExpected` > `checkinExpected`
- ❌ **Violação**: `400 Bad Request` + `InvalidDateRangeException`

### 2️⃣ Disponibilidade do Quarto
- ✅ Sem sobreposição de reservas ativas (CREATED/CHECKED_IN) no mesmo período
- ❌ **Violação**: `409 Conflict` + `RoomUnavailableException`

```java
// Lógica de sobreposição
entradaA < saídaB && entradaB < saídaA
```

### 3️⃣ Capacidade do Quarto
- ✅ Número de hóspedes ≤ capacidade do quarto
- ❌ **Violação**: `400 Bad Request` + `CapacityExceededException`

### 4️⃣ Máquina de Estados (FSM)

```
     CREATED ──checkin──► CHECKED_IN ──checkout──► CHECKED_OUT
        │
        └────cancel───► CANCELED
```

**Transições válidas**:
- `CREATED` → `CHECKED_IN` (check-in)
- `CREATED` → `CANCELED` (cancelamento)
- `CHECKED_IN` → `CHECKED_OUT` (check-out)

❌ **Violações**:
- Check-out sem check-in prévio → `409 Conflict`
- Cancelar após check-in → `409 Conflict`

### 5️⃣ Janela de Check-in
- ✅ Check-in permitido **apenas na data prevista** (`checkin_expected`)
- ❌ **Fora da janela**: `409 Conflict` + `InvalidReservationStateException`

### 6️⃣ Cálculo de Valores

**Valor Estimado** (na criação):
```java
estimatedAmount = dias * precoBaseQuarto
```

**Valor Final** (no check-out):
```java
diarias = max(1, diasEntre(checkinAt, checkoutAt))
finalAmount = diarias * precoBaseQuarto
```

### 7️⃣ Soft Delete
- Quartos com reservas **não são excluídos**, apenas marcados como `INATIVO`

---

## 🚀 Como Executar

### Pré-requisitos

- ☕ **Java 21** ou superior
- 🐬 **MySQL 8.0** rodando localmente
- 📦 **Maven 3.9+** (ou use o wrapper `mvnw`)

### Passo 1: Configurar o Banco de Dados

```bash
# Criar banco de dados
mysql -u root -p

CREATE DATABASE sishotel;
CREATE USER 'sishotel'@'localhost' IDENTIFIED BY 'sishotelpass';
GRANT ALL PRIVILEGES ON sishotel.* TO 'sishotel'@'localhost';
FLUSH PRIVILEGES;
exit;
```

**Resetar banco (se necessário)**:
```bash
mysql -u root -p < reset-database.sql
# Depois recrie o usuário com os comandos acima
```

### Passo 2: Clonar e Configurar

```bash
git clone <seu-repositorio>
cd sishotel
```

Edite `src/main/resources/application.properties` se necessário:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sishotel
spring.datasource.username=sishotel
spring.datasource.password=sishotelpass
```

### Passo 3: Executar Migrations

As migrations do Liquibase rodam automaticamente na inicialização:

```bash
./mvnw clean compile
```

Você verá no log:
```
liquibase.command: Update command completed successfully.
Liquibase: Update has been successful. Rows affected: 12
```

### Passo 4: Rodar a Aplicação

```bash
./mvnw spring-boot:run
```

A aplicação estará disponível em: **http://localhost:8080**

### Passo 5: Acessar Swagger UI

Abra no navegador:
```
http://localhost:8080/swagger-ui.html
```

---

## � Alternativa: MySQL com Docker

Se preferir usar **Docker** para o MySQL (em vez de instalar localmente):

```bash
docker run -d --name sishotel-mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=sishotel -e MYSQL_USER=sishotel -e MYSQL_PASSWORD=sishotelpass -p 3306:3306 -v sishotel_mysql_data:/var/lib/mysql --restart unless-stopped mysql:8.0
```

Depois basta rodar a aplicação normalmente:
```bash
./mvnw spring-boot:run
```

A aplicação se conecta automaticamente ao MySQL rodando no Docker! ✅

**Comandos úteis:**
```bash
# Ver logs do MySQL
docker logs sishotel-mysql

# Parar o container
docker stop sishotel-mysql

# Iniciar o container novamente
docker start sishotel-mysql

# Remover container e dados
docker rm -f sishotel-mysql
docker volume rm sishotel_mysql_data
```

---

## �📡 Endpoints da API

### 🏨 Hóspedes (Guests)

| Método | Endpoint | Descrição | Status Code |
|--------|----------|-----------|-------------|
| `GET` | `/api/guests` | Listar todos os hóspedes | `200 OK` |
| `GET` | `/api/guests/{id}` | Buscar hóspede por ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/guests` | Criar novo hóspede | `201 Created` |
| `PUT` | `/api/guests/{id}` | Atualizar hóspede | `200 OK` / `404 Not Found` |
| `DELETE` | `/api/guests/{id}` | Remover hóspede | `204 No Content` |

### 🛏️ Quartos (Rooms)

| Método | Endpoint | Descrição | Status Code |
|--------|----------|-----------|-------------|
| `GET` | `/api/rooms` | Listar todos os quartos | `200 OK` |
| `GET` | `/api/rooms/{id}` | Buscar quarto por ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/rooms` | Criar novo quarto | `201 Created` |
| `PUT` | `/api/rooms/{id}` | Atualizar quarto | `200 OK` / `404 Not Found` |
| `DELETE` | `/api/rooms/{id}` | Desativar quarto (soft delete) | `204 No Content` |

### 📅 Reservas (Reservations)

| Método | Endpoint | Descrição | Status Code |
|--------|----------|-----------|-------------|
| `GET` | `/api/reservations` | Listar todas as reservas | `200 OK` |
| `GET` | `/api/reservations/{id}` | Buscar reserva por ID | `200 OK` / `404 Not Found` |
| `POST` | `/api/reservations` | Criar nova reserva | `201 Created` / `409 Conflict` |
| `POST` | `/api/reservations/{id}/checkin` | Realizar check-in | `200 OK` / `409 Conflict` |
| `POST` | `/api/reservations/{id}/checkout` | Realizar check-out | `200 OK` / `409 Conflict` |
| `POST` | `/api/reservations/{id}/cancel` | Cancelar reserva | `200 OK` / `409 Conflict` |

---

## 🧪 Exemplos de Uso

### Criar Hóspede

```bash
curl -X POST http://localhost:8080/api/guests \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Maria Santos",
    "document": "12345678900",
    "email": "maria@example.com",
    "phone": "+55-11-98765-4321"
  }'
```

**Resposta** (`201 Created`):
```json
{
  "id": "uuid-gerado",
  "fullName": "Maria Santos",
  "document": "12345678900",
  "email": "maria@example.com",
  "phone": "+55-11-98765-4321",
  "createdAt": "2025-10-25T14:30:00Z"
}
```

### Criar Quarto

```bash
curl -X POST http://localhost:8080/api/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "number": 102,
    "type": "DELUXE",
    "capacity": 3,
    "pricePerNight": 380.00
  }'
```

### Criar Reserva

```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "guestId": "uuid-hospede",
    "roomId": "uuid-quarto",
    "checkinExpected": "2025-11-10",
    "checkoutExpected": "2025-11-12"
  }'
```

**Resposta** (`201 Created`):
```json
{
  "id": "uuid-reserva",
  "guestId": "uuid-hospede",
  "roomId": "uuid-quarto",
  "checkinExpected": "2025-11-10",
  "checkoutExpected": "2025-11-12",
  "status": "CREATED",
  "estimatedAmount": 760.00,
  "createdAt": "2025-10-25T14:35:00Z"
}
```

### Realizar Check-in

```bash
curl -X POST http://localhost:8080/api/reservations/{id}/checkin
```

**Resposta** (`200 OK`):
```json
{
  "id": "uuid-reserva",
  "status": "CHECKED_IN",
  "checkinAt": "2025-11-10T15:00:00Z",
  "updatedAt": "2025-11-10T15:00:00Z"
}
```

### Realizar Check-out

```bash
curl -X POST http://localhost:8080/api/reservations/{id}/checkout
```

**Resposta** (`200 OK`):
```json
{
  "id": "uuid-reserva",
  "status": "CHECKED_OUT",
  "checkoutAt": "2025-11-12T12:00:00Z",
  "finalAmount": 760.00,
  "updatedAt": "2025-11-12T12:00:00Z"
}
```

### Cancelar Reserva

```bash
curl -X POST http://localhost:8080/api/reservations/{id}/cancel
```

---

## 📖 Swagger/OpenAPI

A documentação interativa está disponível em:

**Swagger UI**: http://localhost:8080/swagger-ui.html

**OpenAPI JSON**: http://localhost:8080/v3/api-docs

**Exportar OpenAPI YAML**:
```bash
curl http://localhost:8080/v3/api-docs.yaml -o openapi.yaml
```

Recursos:
- ✅ Visualizar todos os endpoints
- ✅ Testar requisições diretamente na UI
- ✅ Ver modelos de dados (schemas)
- ✅ Validações e códigos de resposta
- ✅ Exportar especificação OpenAPI 3.0 (JSON/YAML)

### Coleção Postman

Importar a coleção no Postman: `sishotel-postman-collection.json`

1. Abra o Postman
2. Import → Upload Files
3. Selecione `sishotel-postman-collection.json`
4. Configure a variável `{{baseUrl}}` para `http://localhost:8080`
5. Use as variáveis `{{guestId}}`, `{{roomId}}`, `{{reservationId}}` nos requests

---

## 🧠 Decisões de Arquitetura (ADRs)

### ADR 1: Arquitetura em 3 Camadas (MVC)

**Contexto**: Necessidade de organização clara e manutenibilidade.

**Decisão**: Adotamos **Controller → Service → Repository** com DTOs para entrada/saída.

**Consequências**:
- ✅ Separação de responsabilidades
- ✅ Facilita testes unitários
- ✅ Reutilização de lógica de negócio
- ⚠️ Overhead em projetos muito simples

### ADR 2: UUIDs como Chaves Primárias (String)

**Contexto**: Portabilidade entre bancos (H2, MySQL, PostgreSQL).

**Decisão**: IDs no formato `CHAR(36)` representando UUIDs.

**Consequências**:
- ✅ Compatibilidade universal
- ✅ Geração no backend (sem dependência de auto-increment)
- ⚠️ Performance inferior a BIGINT em grandes volumes

### ADR 3: Soft Delete para Quartos

**Contexto**: Quartos com histórico de reservas não devem ser excluídos.

**Decisão**: Marcar quartos como `INATIVO` em vez de deletar.

**Consequências**:
- ✅ Preserva integridade referencial
- ✅ Permite auditoria
- ⚠️ Necessita filtros em queries

### ADR 4: Validação de Check-in no Dia Esperado

**Contexto**: Evitar check-ins fora do período contratado.

**Decisão**: Permitir check-in **apenas na data `checkinExpected`**.

**Consequências**:
- ✅ Regra de negócio clara
- ⚠️ Menos flexibilidade (pode ser ajustado conforme política do hotel)

---

## ⚠️ Tratamento de Erros

Todos os erros retornam um payload padronizado:

```json
{
  "code": "ERROR_CODE",
  "message": "Mensagem descritiva",
  "details": "Detalhes adicionais (opcional)",
  "timestamp": "2025-10-25T14:40:00Z"
}
```

### Códigos de Status HTTP

| Status | Cenário | Exception |
|--------|---------|-----------|
| `400 Bad Request` | Validação de campos, datas inválidas | `InvalidDateRangeException`, `CapacityExceededException` |
| `404 Not Found` | Recurso não encontrado | `ResourceNotFoundException` |
| `409 Conflict` | Quarto indisponível, transição FSM inválida | `RoomUnavailableException`, `InvalidReservationStateException` |
| `422 Unprocessable Entity` | Check-in fora da janela (opcional) | - |
| `500 Internal Server Error` | Erros não tratados | `Exception` |

---

## ✅ Testes

### Executar Testes Unitários

```bash
./mvnw test
```

Os testes usam **H2 em memória** e não dependem do MySQL.

---

## 🐛 Troubleshooting

### Erro: Liquibase Validation Failed

Se você ver erros relacionados ao Liquibase, execute:

```bash
# Opção 1: Resetar banco (recomendado em desenvolvimento)
mysql -u root -p < reset-database.sql

# Recrie o banco e usuário
mysql -u root -p
CREATE DATABASE sishotel;
CREATE USER 'sishotel'@'localhost' IDENTIFIED BY 'sishotelpass';
GRANT ALL PRIVILEGES ON sishotel.* TO 'sishotel'@'localhost';
FLUSH PRIVILEGES;
```

### Porta 8080 já em uso

```bash
# Windows PowerShell
Get-Process -Id (Get-NetTCPConnection -LocalPort 8080).OwningProcess | Stop-Process

# Ou altere a porta em application.properties
server.port=8081
```

### MySQL não está rodando

```bash
# Verificar status do MySQL
# Windows: Verifique no Serviços do Windows
services.msc

# Ou inicie manualmente
net start MySQL80
```

---

## 📦 Build e Deploy

### Gerar JAR

```bash
./mvnw clean package -DskipTests
```

O JAR estará em: `target/sishotel-0.0.1-SNAPSHOT.jar`

### Executar JAR

```bash
java -jar target/sishotel-0.0.1-SNAPSHOT.jar
```

---


