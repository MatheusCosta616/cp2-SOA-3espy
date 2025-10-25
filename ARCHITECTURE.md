# Arquitetura do Sistema SisHotel

## Diagrama de Camadas

```
┌─────────────────────────────────────────────────────────────────┐
│                    CAMADA DE APRESENTAÇÃO                       │
│                      (REST Controllers)                         │
│                                                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐ │
│  │   Guest      │  │    Room      │  │    Reservation       │ │
│  │  Controller  │  │  Controller  │  │    Controller        │ │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────────────┘ │
│         │                  │                  │                 │
│         │ HTTP/JSON        │ HTTP/JSON        │ HTTP/JSON       │
└─────────┼──────────────────┼──────────────────┼─────────────────┘
          │                  │                  │
          │                  │                  │
┌─────────▼──────────────────▼──────────────────▼─────────────────┐
│                  CAMADA DE NEGÓCIO (Services)                   │
│                                                                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │   Guest      │  │    Room      │  │    Reservation       │  │
│  │   Service    │  │   Service    │  │    Service           │  │
│  │              │  │              │  │                      │  │
│  │ • CRUD       │  │ • CRUD       │  │ • Validar Datas      │  │
│  │              │  │ • Soft Del   │  │ • Validar FSM        │  │
│  │              │  │              │  │ • Disponibilidade    │  │
│  │              │  │              │  │ • Check-in/out       │  │
│  │              │  │              │  │ • Calcular Valores   │  │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────────────┘  │
│         │                  │                  │                  │
└─────────┼──────────────────┼──────────────────┼──────────────────┘
          │                  │                  │
          │ JPA/Hibernate    │ JPA/Hibernate    │ JPA/Hibernate
          │                  │                  │
┌─────────▼──────────────────▼──────────────────▼──────────────────┐
│              CAMADA DE PERSISTÊNCIA (Repositories)               │
│                    Spring Data JPA + Hibernate                   │
│                                                                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐   │
│  │   Guest      │  │    Room      │  │    Reservation       │   │
│  │  Repository  │  │  Repository  │  │    Repository        │   │
│  │              │  │              │  │                      │   │
│  │ • findAll    │  │ • findAll    │  │ • findOverlapping    │   │
│  │ • findById   │  │ • findById   │  │ • findByRoomId       │   │
│  │ • save       │  │ • save       │  │ • findByStatus       │   │
│  │ • delete     │  │              │  │                      │   │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────────────┘   │
│         │                  │                  │                   │
└─────────┼──────────────────┼──────────────────┼───────────────────┘
          │                  │                  │
          │    JDBC          │    JDBC          │    JDBC
          │                  │                  │
┌─────────▼──────────────────▼──────────────────▼───────────────────┐
│                       BANCO DE DADOS                               │
│                         MySQL 8.0                                  │
│                                                                    │
│  ┌────────────┐    ┌────────────┐    ┌──────────────────────┐    │
│  │   guests   │    │   rooms    │    │    reservations      │    │
│  ├────────────┤    ├────────────┤    ├──────────────────────┤    │
│  │ id (PK)    │◄───┤ id (PK)    │    │ id (PK)              │    │
│  │ full_name  │    │ number     │    │ guest_id (FK) ───────┼──► │
│  │ document   │    │ type       │    │ room_id (FK)  ───────┼──► │
│  │ email      │    │ capacity   │    │ checkin_expected     │    │
│  │ phone      │    │ price/night│    │ checkout_expected    │    │
│  │ created_at │    │ status     │    │ status (FSM)         │    │
│  └────────────┘    └────────────┘    │ estimated_amount     │    │
│                                       │ final_amount         │    │
│                                       │ timestamps           │    │
│                                       └──────────────────────┘    │
└────────────────────────────────────────────────────────────────────┘
```

## Fluxo de Requisição (Exemplo: Criar Reserva)

```
1. Cliente HTTP POST /api/reservations
         │
         ▼
2. ReservationController.create(dto)
         │
         ├─ Valida @Valid (Bean Validation)
         │
         ▼
3. ReservationService.create(dto)
         │
         ├─ Valida datas (checkout > checkin)
         ├─ Busca Guest e Room (repositories)
         ├─ Valida status do quarto (ATIVO)
         ├─ Valida disponibilidade (sem overlap)
         ├─ Calcula estimatedAmount
         ├─ Cria Reservation com status=CREATED
         │
         ▼
4. ReservationRepository.save(reservation)
         │
         ├─ Hibernate persiste no MySQL
         │
         ▼
5. Retorna 201 Created + ReservationResponseDTO
```

## Máquina de Estados (FSM) - Reservas

```
          ┌─────────────────┐
          │     CREATED     │◄── Nova reserva criada
          └────────┬────────┘
                   │
        ┌──────────┼─────────────┐
        │          │             │
        │ cancel() │             │ checkIn()
        │          │             │
        ▼          ▼             ▼
   ┌─────────┐         ┌──────────────┐
   │CANCELED │         │ CHECKED_IN   │
   └─────────┘         └──────┬───────┘
                              │
                              │ checkOut()
                              │
                              ▼
                       ┌──────────────┐
                       │ CHECKED_OUT  │
                       └──────────────┘

Regras:
• CREATED → CHECKED_IN (apenas na data prevista)
• CREATED → CANCELED (permitido a qualquer momento)
• CHECKED_IN → CHECKED_OUT (calcula valor final)
• CANCELED e CHECKED_OUT são estados finais
```

## Validações de Negócio

```
┌─────────────────────────────────────────────────────────┐
│             VALIDAÇÕES NA CRIAÇÃO DE RESERVA            │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  1. ✅ Datas válidas                                    │
│     → checkoutExpected > checkinExpected                │
│     → Status: 400 Bad Request                           │
│                                                         │
│  2. ✅ Hóspede existe                                   │
│     → GuestRepository.findById()                        │
│     → Status: 404 Not Found                             │
│                                                         │
│  3. ✅ Quarto existe e está ATIVO                       │
│     → RoomRepository.findById()                         │
│     → room.status == ATIVO                              │
│     → Status: 404 Not Found / 409 Conflict              │
│                                                         │
│  4. ✅ Sem sobreposição de reservas                     │
│     → Query: startA < endB && startB < endA             │
│     → Ignora reservas CANCELED                          │
│     → Status: 409 Conflict                              │
│                                                         │
│  5. ✅ Capacidade suficiente                            │
│     → room.capacity >= numberOfGuests                   │
│     → Status: 400 Bad Request                           │
│                                                         │
│  6. ✅ Calcula valor estimado                           │
│     → dias = checkout - checkin                         │
│     → estimatedAmount = dias * pricePerNight            │
│                                                         │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│                VALIDAÇÕES NO CHECK-IN                   │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  1. ✅ Status == CREATED                                │
│     → Transição FSM válida                              │
│     → Status: 409 Conflict                              │
│                                                         │
│  2. ✅ Data atual == checkinExpected                    │
│     → Janela de check-in                                │
│     → Status: 409 Conflict                              │
│                                                         │
│  3. ✅ Atualiza status → CHECKED_IN                     │
│     → checkinAt = now()                                 │
│                                                         │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│               VALIDAÇÕES NO CHECK-OUT                   │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  1. ✅ Status == CHECKED_IN                             │
│     → Transição FSM válida                              │
│     → Status: 409 Conflict                              │
│                                                         │
│  2. ✅ Calcula valor final                              │
│     → diarias = max(1, dias entre checkin e checkout)   │
│     → finalAmount = diarias * pricePerNight             │
│                                                         │
│  3. ✅ Atualiza status → CHECKED_OUT                    │
│     → checkoutAt = now()                                │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

## Tecnologias por Camada

| Camada | Tecnologias |
|--------|------------|
| **Apresentação** | Spring Web MVC, REST Controllers, Jackson JSON |
| **Negócio** | Spring Services, Jakarta Bean Validation |
| **Persistência** | Spring Data JPA, Hibernate ORM, Flyway Migrations |
| **Banco de Dados** | MySQL 8.0 (produção), H2 (testes) |
| **Documentação** | SpringDoc OpenAPI, Swagger UI |
| **Testes** | JUnit 5, Spring Boot Test, H2 in-memory |

## Padrões Arquiteturais Aplicados

### 1. **Layered Architecture (3-Tier)**
- Separação clara entre apresentação, negócio e dados
- Cada camada depende apenas da camada inferior

### 2. **Repository Pattern**
- Abstração do acesso a dados via interfaces
- Spring Data JPA gera implementações automaticamente

### 3. **DTO Pattern**
- Objetos de transferência separados das entidades
- Evita exposição de detalhes internos
- Facilita versionamento da API

### 4. **Service Layer Pattern**
- Lógica de negócio centralizada
- Transações gerenciadas por @Transactional
- Reutilizável e testável

### 5. **Dependency Injection**
- Inversão de controle via Spring
- Construtor injection (imutabilidade)
- Facilita testes e manutenção

### 6. **Exception Handling**
- GlobalExceptionHandler centralizado
- Responses padronizados (ApiErrorResponse)
- Status codes HTTP adequados

---

**Desenvolvido para FIAP 3ESPY 2025 - CP2**
