# İnsan Kaynakları Yönetim Sistemi (HRMS)

Personel, izin, maaş (bordro) ve rol bazlı yetkilendirme yönetimi sunan, uçtan uca bir web uygulaması.

**Teknolojiler:** Java 17 · Spring Boot 3 · Spring Security (JWT) · Spring Data JPA/Hibernate · PostgreSQL / H2 · React 18 (Vite) · Docker · GitHub Actions

---

## Özellikler

| Modül | Neler yapıyor |
|---|---|
| **Kimlik doğrulama** | JWT tabanlı stateless giriş, BCrypt parola şifreleme, süresi dolan oturumda otomatik çıkış |
| **Yetkilendirme (RBAC)** | 4 rol: `ADMIN`, `HR`, `MANAGER`, `EMPLOYEE`. Endpoint seviyesinde `@PreAuthorize`, servis seviyesinde ek iş kuralı kontrolleri |
| **Personel** | CRUD, arama + sayfalama, departman ve yönetici ilişkisi, mantıksal silme (soft delete), isteğe bağlı giriş hesabı oluşturma. Maaş bilgisi yalnızca `ADMIN`/`HR` rolüne döner |
| **İzin yönetimi** | İzin talebi, hafta sonu hariç iş günü hesabı, tarih çakışması kontrolü, yıllık izin bakiyesi, onay/red akışı (yönetici yalnızca kendi ekibini, İK/Admin herkesi), kendi talebini onaylama engeli, iptal |
| **Bordro** | Brüt → net hesabı: SGK işçi payı, işsizlik sigortası, **kümülatif dilimli gelir vergisi**, damga vergisi. Dönem bazlı toplu üretim (idempotent), çalışanın kendi bordrosu |
| **Panel** | Aktif personel, bekleyen talepler, bugün izinli olanlar, departman dağılımı |
| **Altyapı** | Merkezi hata yönetimi, Bean Validation, Swagger/OpenAPI, Docker Compose, CI, birim testleri |

## Mimari

```
React (Vite)  ──HTTP/JSON + Bearer JWT──▶  Spring Boot REST API  ──JPA──▶  PostgreSQL
  Login / Panel / Personel /                Controller → Service → Repository
  İzin / Bordro                             Security filter chain (JWT) · RBAC · GlobalExceptionHandler
```

```
hrms/
├── backend/    Spring Boot (controller, service, repository, entity, dto, security, config, exception)
├── frontend/   React + Vite (sayfalar, AuthContext, axios istemcisi)
├── database/   schema.sql (referans şema) + sample_queries.sql (raporlama sorguları)
├── docker-compose.yml
└── .github/workflows/ci.yml
```

Önemli tasarım kararları:

- **DTO (record) kullanımı:** Entity'ler API'ye doğrudan açılmaz; maaş gibi alanlar role göre filtrelenir.
- **`open-in-view: false`** ve servis katmanında `@Transactional` sınırları: lazy-loading hatalarını ve gizli sorguları önler.
- **Bordro hesabı ayrı bir bileşende (`PayrollCalculator`)**, veritabanından bağımsız ve birim test edilebilir.
- **Kümülatif vergi matrahı:** Yıl içindeki önceki bordroların matrahı toplanır, vergi dilimleri ay ay doğru uygulanır.
- **İzin çakışması** JPQL ile veritabanında kontrol edilir; yıllık izin bakiyesi onaylı + bekleyen talepleri kapsar.

## Çalıştırma

### Seçenek 1 – Yerel geliştirme (H2 bellek içi veritabanı, kurulum gerektirmez)

Gereksinimler: JDK 17+, Maven 3.9+, Node 20+

```bash
# Terminal 1 – Backend (http://localhost:8080)
cd backend
mvn spring-boot:run

# Terminal 2 – Frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

`dev` profilinde demo veriler otomatik yüklenir. Swagger arayüzü: <http://localhost:8080/swagger-ui.html>

### Seçenek 2 – Docker Compose (PostgreSQL ile)

```bash
docker compose up --build
```

Uygulama: <http://localhost:3000> · API: <http://localhost:8080>

### Demo hesapları

| Kullanıcı | Parola | Rol |
|---|---|---|
| `admin` | `Admin123!` | ADMIN |
| `ik` | `Hr123456!` | HR |
| `mudur` | `Manager123!` | MANAGER (Can ve Zeynep'in yöneticisi) |
| `calisan` | `Employee123!` | EMPLOYEE |
| `calisan2` | `Employee123!` | EMPLOYEE |

> Gerçek kullanımda `APP_SEED_DATA=false` yapın ve `JWT_SECRET` değerini değiştirin.

### Testler

```bash
cd backend && mvn test
```

## API özeti

| Metot | Yol | Yetki |
|---|---|---|
| POST | `/api/auth/login` | herkes |
| GET | `/api/auth/me` | giriş yapmış |
| GET | `/api/dashboard` | giriş yapmış |
| GET | `/api/departments` | giriş yapmış |
| POST/PUT | `/api/departments` | ADMIN, HR |
| DELETE | `/api/departments/{id}` | ADMIN |
| GET | `/api/employees?q=&page=&size=` | ADMIN, HR, MANAGER |
| POST/PUT/DELETE | `/api/employees` | ADMIN, HR |
| POST | `/api/leaves` | giriş yapmış (kendi adına) |
| GET | `/api/leaves/my`, `/api/leaves/balance` | giriş yapmış |
| GET | `/api/leaves/pending` | ADMIN, HR, MANAGER (yönetici: yalnızca ekibi) |
| POST | `/api/leaves/{id}/review` | ADMIN, HR, MANAGER |
| POST | `/api/leaves/{id}/cancel` | talep sahibi |
| POST | `/api/payrolls/generate` | ADMIN, HR |
| GET | `/api/payrolls?year=&month=` | ADMIN, HR |
| GET | `/api/payrolls/my` | giriş yapmış |

## Bilinen sınırlamalar ve geliştirme fikirleri

- Bordro modeli sadeleştirilmiştir (asgari ücret istisnası, SGK tavanı, resmi tatiller yok). Vergi dilimleri `PayrollCalculator` içinde sabittir; her yıl mevzuata göre güncellenmelidir.
- Şema şu an Hibernate ile üretiliyor; `database/schema.sql` referanstır. Sonraki adım: Flyway ile sürümlü migration.
- Eklenebilecekler: entegrasyon testleri (Testcontainers), refresh token, denetim (audit) logu, PDF bordro çıktısı, e-posta bildirimi, resmi tatil takvimi.
**English**

> **Human Resources Management System** — Java, Spring Boot, React, PostgreSQL, Docker
> - Built a full-stack HR platform covering employee records, leave management, payroll and access control (REST API + React SPA).
> - Implemented stateless JWT authentication with Spring Security and role-based authorization (4 roles), including field-level salary visibility.
> - Designed leave workflow rules: overlap detection, business-day calculation, balance validation and team-scoped approvals.
> - Developed a payroll engine with progressive cumulative income-tax brackets, covered by unit tests.
> - Containerized with Docker Compose (PostgreSQL) and set up a GitHub Actions CI pipeline
