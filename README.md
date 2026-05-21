# Leave Management System

REST API sistem pengajuan cuti karyawan — dibangun dengan Spring Boot 3, PostgreSQL, dan Redis.

## Tech Stack
- Java 17
- Spring Boot 3.2
- PostgreSQL 15
- Redis 7
- JWT Authentication
- Flyway Migration
- Swagger / OpenAPI
- Docker + Docker Compose

## Cara Menjalankan

### Option 1 — Local (tanpa Docker untuk app)

**Prasyarat:** Java 17, Maven, PostgreSQL, Redis sudah terinstall.

1. Buat database PostgreSQL:
```sql
CREATE DATABASE leave_db;
```

2. Jalankan Redis (via Docker):
```bash
docker run -d -p 6379:6379 redis:7-alpine
```

3. Sesuaikan konfigurasi di `src/main/resources/application.yml` jika perlu.

4. Jalankan aplikasi:
```bash
mvn spring-boot:run
```

### Option 2 — Full Docker Compose

```bash
docker-compose up --build
```

Semua service (app + postgres + redis) akan berjalan sekaligus.

## Akses API

| URL | Keterangan |
|-----|------------|
| http://localhost:8080/swagger-ui.html | Swagger UI |
| http://localhost:8080/api-docs | OpenAPI JSON |

## Akun Default (dari seed data)

| Email | Password | Role |
|-------|----------|------|
| manager@company.com | password123 | MANAGER |
| budi@company.com | password123 | EMPLOYEE |
| siti@company.com | password123 | EMPLOYEE |
| andi@company.com | password123 | EMPLOYEE |

## Endpoint

### Auth
| Method | Endpoint | Akses |
|--------|----------|-------|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |

### Leave
| Method | Endpoint | Akses |
|--------|----------|-------|
| POST | /api/leaves | Employee |
| GET | /api/leaves/my | Employee |
| GET | /api/leaves/quota | Employee |
| GET | /api/leaves | Manager |
| GET | /api/leaves/{id} | Manager |
| PUT | /api/leaves/{id}/approve | Manager |
| PUT | /api/leaves/{id}/reject | Manager |

## Cara Test API

1. Login via `POST /api/auth/login`
2. Copy token dari response
3. Klik **Authorize** di Swagger UI, masukkan token
4. Test semua endpoint

## Business Rules

- Start date tidak boleh lebih besar dari end date
- Employee tidak boleh mengambil cuti melebihi quota tahunan (default 12 hari)
- Employee tidak boleh memiliki approved leave yang overlap
- Hanya manager yang dapat approve/reject leave
- Hanya leave dengan status PENDING yang dapat diproses
