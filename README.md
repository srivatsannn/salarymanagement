# Salary Management Tool

A minimal yet production-quality salary management tool for organizations of 10,000+ employees, built for HR Managers.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3.3, Spring Data JPA, H2 Database |
| Frontend | React 19, TypeScript, Vite 8, MUI 9, Recharts, TanStack React Query |
| Testing | JUnit 5, Mockito (backend) / Vitest, React Testing Library (frontend) |

## Quick Start

### Prerequisites

- Java 21+
- Node.js 22+

### Backend

```bash
cd backend
./gradlew bootRun
```

The backend starts on `http://localhost:8080` and automatically:
- Creates the H2 database file
- Seeds 10,000 employees on first run (~1 second)
- Exposes the H2 console at `http://localhost:8080/h2-console`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend starts on `http://localhost:5173` and proxies API requests to the backend.

### Run Tests

**Backend:**
```bash
cd backend && ./gradlew test
```

**Frontend:**
```bash
cd frontend && npx vitest run
```

## Architecture

```
┌─────────────────────┐       ┌──────────────────────┐       ┌──────────┐
│   React + Vite FE   │──────▶│  Spring Boot 3 REST  │──────▶│   H2 DB  │
│   MUI + Recharts    │◀──────│  API (port 8080)     │◀──────│  (File)  │
│   (port 5173)       │  CORS  │                      │       │          │
└─────────────────────┘       └──────────────────────┘       └──────────┘
```

## API Endpoints

### Employee CRUD
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/employees` | List (paginated, searchable) |
| POST | `/api/v1/employees` | Create |
| GET | `/api/v1/employees/{id}` | Get by ID |
| PUT | `/api/v1/employees/{id}` | Update |
| DELETE | `/api/v1/employees/{id}` | Delete |

### Salary Insights
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/insights/global` | Global min/max/avg/total |
| GET | `/api/v1/insights/salaries-by-country` | Per-country stats |
| GET | `/api/v1/insights/average-salary?country=` | Avg salary by job title + country |
| GET | `/api/v1/insights/departments` | Dept headcount + avg salary |

## Features

- **Employee Management**: Full CRUD with server-side pagination, search, and filters
- **Salary Insights Dashboard**: Global stats cards, country salary charts, job title analysis, department breakdown
- **10K Employee Seed**: Realistic distribution of countries, departments, and job titles with proper salary ranges

## Design Decisions

See [PLANNING.md](./PLANNING.md) for detailed architecture notes and trade-off analysis.
