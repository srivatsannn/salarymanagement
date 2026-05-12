# Salary Management Tool — Planning & Design

## Overview

A minimal yet production-quality salary management tool for an organization of 10,000 employees. Built for the HR Manager persona.

---

## Architecture

```
┌─────────────────────┐       ┌──────────────────────┐       ┌──────────┐
│   React + Vite FE   │──────▶│  Spring Boot 3 REST  │──────▶│   H2 DB  │
│   MUI + Recharts    │◀──────│  API (port 8080)     │◀──────│  (File)  │
│   (port 5173)       │  CORS  │                      │       │          │
└─────────────────────┘       └──────────────────────┘       └──────────┘
```

### Backend (Java 17 + Spring Boot 3)
- **Framework**: Spring Boot 3.x with Spring Web, Spring Data JPA
- **Database**: H2 in file mode (relational, zero setup, SQL-compatible)
- **Build Tool**: Gradle with Kotlin DSL
- **Testing**: JUnit 5, Mockito, Spring Boot Test with `@DataJpaTest` and `@WebMvcTest`

### Frontend (React 18 + Vite)
- **Framework**: React 18 with TypeScript
- **Build Tool**: Vite
- **Component Library**: MUI 5 (Material UI)
- **Charts**: Recharts
- **State/API**: React Query (TanStack Query)
- **Testing**: Vitest + React Testing Library + MSW (Mock Service Worker)

---

## Data Model: Employee

| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PK, auto-increment |
| first_name | VARCHAR(100) | NOT NULL |
| last_name | VARCHAR(100) | NOT NULL |
| email | VARCHAR(255) | NOT NULL, UNIQUE |
| job_title | VARCHAR(100) | NOT NULL |
| department | VARCHAR(100) | NOT NULL |
| country | VARCHAR(100) | NOT NULL |
| salary | DOUBLE | NOT NULL, >= 0 |
| created_at | TIMESTAMP | Auto-set on insert |
| updated_at | TIMESTAMP | Auto-set on update |

Why these fields:
- **Email**: Generated as `firstname.lastname@company.com` — useful identifier for HR managers
- **Department**: Meaningful grouping beyond just job title
- **created_at / updated_at**: Audit trail for HR operations

---

## API Design

All endpoints prefixed with `/api/v1/`.

### Employee CRUD

| Method | Endpoint | Description | Query Params |
|--------|----------|-------------|--------------|
| GET | `/api/v1/employees` | List employees (paginated) | `page`, `size`, `search`, `country`, `jobTitle` |
| POST | `/api/v1/employees` | Create employee | — |
| GET | `/api/v1/employees/{id}` | Get by ID | — |
| PUT | `/api/v1/employees/{id}` | Update employee | — |
| DELETE | `/api/v1/employees/{id}` | Delete employee | — |

### Salary Insights

| Method | Endpoint | Description | Query Params |
|--------|----------|-------------|--------------|
| GET | `/api/v1/insights/salaries-by-country` | Min/max/avg/count per country | — |
| GET | `/api/v1/insights/average-salary` | Avg salary by job title + country | `country` (optional filter) |
| GET | `/api/v1/insights/department-stats` | Avg salary, headcount per dept | — |

### Key Design Decisions

**Why pagination with Spring Data Pageable?**
- Offset-based pagination works well for 10k records
- Spring Data JPA provides built-in `Page` support
- Server-side pagination prevents over-fetching

**Why React Query for state management?**
- Automatic caching and background refetching
- Built-in loading/error states
- Optimistic updates for mutations

**Why H2 over SQLite?**
- Native Spring Boot support (no custom Hibernate dialect needed)
- File mode persists data across restarts
- SQL-compatible, can swap to PostgreSQL later with one config change

**Why separate insights endpoints instead of in-memory computation?**
- Database aggregation queries are efficient even at 10k rows
- Reduces data transfer (only aggregated results go over the wire)
- SQL GROUP BY is highly optimized

---

## Seed Script Strategy

- **Data files**: `first_names.txt` (50 names), `last_names.txt` (100 names)
- **Job titles**: 20 titles with realistic salary ranges
- **Countries**: 10 countries with weighted distribution
- **Departments**: 8 departments
- **Bulk insert**: Spring Data JPA `saveAll` with `hibernate.jdbc.batch_size=50`
- **Idempotent**: Truncates table on each run (since devs run it regularly)
- **Performance target**: < 2 seconds for 10k records

---

## Test Strategy

### Backend Tests
- **Unit tests**: Service layer with mocked repositories
- **Integration tests**: `@DataJpaTest` for repository layer
- **API tests**: `@WebMvcTest` for controllers with mocked services
- **Coverage targets**: Core service logic, validation, edge cases

### Frontend Tests
- **Component tests**: Vitest + React Testing Library
- **User interaction tests**: Form submission, delete confirmation, search
- **API mocking**: MSW for intercepting API calls

---

## Cost & Complexity Analysis

| Concern | Mitigation |
|---------|------------|
| 10k records in H2 | H2 handles millions; 10k is trivial |
| Seed script performance | Batch insert with tuned batch size |
| UI rendering 10k rows | Server-side pagination — only 1 page at a time |
| API response time | Spring Data `Pageable` + indexed columns |
| Data loss (H2 file) | File mode persists; can swap to Postgres easily |
