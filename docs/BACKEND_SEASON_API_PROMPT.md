# Backend vazifa: Sayt fasli (Season) global sozlamasi

**Loyiha:** `urspi-new-api` (Spring Boot 4, Java 21, PostgreSQL, Redis cache, JWT, RBAC permissions)
**Frontend:** `new.urspi.uz` — hozir fasl `localStorage` da saqlanadi, shu sababli faqat admin brauzerida ko'rinadi.

**Maqsad:** aktiv faslni (`bahor`, `yoz`, `kuz`, `qish`) bazada saqlash va barcha tashrif buyuruvchilarga ko'rsatish.

---

## 1. Loyiha qoidalari (tekshirilgan)

| Mavzu | Loyihadagi qoida |
|---|---|
| Javob formati | `RestApiResponse` → `{ "message": "...", "data": ... }` |
| Xato | `GlobalExceptionHandler`: `BadRequestException` → 400, `ResourceNotFoundException` → 404 |
| Xavfsizlik | `SecurityConfig`: `/api/landing/**` → `permitAll()`, `/api/**` → `authenticated()`. Rol emas, **permission** tekshiriladi: `@PreAuthorize("hasAuthority('...')")` |
| Permission nomi | `Resource × Action` dan avtomatik: `RESOURCE_ACTION` (Action: `VIEW`, `EDIT`, `DELETE`, `CREATE`). `ROLE_ADMIN` ishlatilmaydi |
| Kesh | Redis, `CacheNames` konstantalari, TTL 30 daqiqa, `disableCachingNullValues()` |
| Audit | `@Auditable(action = AuditAction.X, entity = "...")` (aspect orqali `audit_logs` ga yoziladi) |
| Entity | `BaseEntity` dan meros: `id`, `createdAt`, `updatedAt`, `status`, `createdUsername` |
| Migratsiya | Flyway/Liquibase **yo'q**. Jadval `spring.jpa.hibernate.ddl-auto` orqali yaratiladi |
| Profil | `docker` (server) va `dev`: `update`. `prod`: `validate` (jadval qo'lda yaratilishi kerak) |

---

## 2. Qo'shiladigan joylar

Paket: `uz.urspi.newurspi.sitesettings`

| Fayl | Nima qilinadi |
|---|---|
| `utils/Resource.java` | `SITE_SETTING` qo'shish → `SITE_SETTING_VIEW`, `SITE_SETTING_EDIT` permissionlari avtomatik yaratiladi |
| `utils/TableName.java` | `SITE_SETTINGS = "site_settings"` |
| `utils/CacheNames.java` | `SITE_SETTINGS = "site-settings"` |
| `sitesettings/SiteSetting.java` | Entity (`BaseEntity` dan meros) |
| `sitesettings/repository/SiteSettingRepository.java` | `findBySettingKey(String)` |
| `sitesettings/dto/SeasonDTO.java` | `season` maydoni (request) |
| `sitesettings/response/SeasonResponse.java` | `season`, `updatedAt` (response) |
| `sitesettings/response/SeasonResponseApi.java` | Swagger uchun wrapper |
| `sitesettings/service/SiteSettingService.java` + `impl/SiteSettingServiceImpl.java` | Biznes logika, kesh, audit, validatsiya |
| `sitesettings/controller/SeasonLandingController.java` | `GET /api/landing/season` (public) |
| `sitesettings/controller/SeasonSettingsController.java` | `GET/PUT /api/settings/season` (admin) |
| `roles/RoleDataLoader.java` | **Muhim:** `ADMIN` roli faqat yo'q bo'lsa yaratiladi. Mavjud `ADMIN` ga yangi permissionlar tushmaydi. Shu sababli `ADMIN` uchun ham `allPermissions` sinxronlash qo'shilishi kerak (SUPER_ADMIN kabi) |

---

## 3. Ma'lumotlar bazasi

Jadval: `site_settings` (key-value, kelajakda boshqa sozlamalar uchun)

| Ustun | Tur | Izoh |
|---|---|---|
| `id` | BIGSERIAL PK | `BaseEntity` dan |
| `setting_key` | VARCHAR(100) NOT NULL UNIQUE | Masalan: `app_season` |
| `setting_value` | VARCHAR(255) NULL | `bahor`, `yoz`, `kuz`, `qish` yoki `NULL` (o'chirilgan) |
| `updated_by` | VARCHAR(100) NULL | Kim o'zgartirgani |
| `updated_at` | TIMESTAMP | `BaseEntity` dan |
| `created_at`, `status`, `created_username` | — | `BaseEntity` dan |

**Default yozuv:** migratsiya yo'q, shuning uchun `SiteSettingServiceImpl` ichida `getOrCreate("app_season")` — yozuv bo'lmasa `setting_value = NULL` bilan yaratadi.

**Prod (`ddl-auto: validate`) uchun qo'lda SQL** (server `docker` profilida ishlagani uchun shart emas):

```sql
CREATE TABLE IF NOT EXISTS site_settings (
    id BIGSERIAL PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(255),
    updated_by VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_username VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

---

## 4. Validatsiya

`season` qiymati:
- `null` yoki faqat bo'shliq (`""`) → fasl o'chiriladi, `setting_value = NULL`.
- Aks holda `trim().toLowerCase()` qilinadi va faqat `bahor`, `yoz`, `kuz`, `qish` qabul qilinadi.
- Boshqa qiymat → `BadRequestException` (400), masalan: `"Season must be one of: bahor, yoz, kuz, qish"`.

---

## 5. Endpointlar

### 5.1 Public: aktiv fasl (token shart emas)

```http
GET /api/landing/season
```

`/api/landing/**` allaqachon `permitAll()` da, shuning uchun qo'shimcha sozlash kerak emas.

**200 OK:**
```json
{
  "message": "Season fetched successfully",
  "data": { "season": "qish", "updatedAt": "2026-11-27T16:50:00" }
}
```

Fasl o'chirilgan bo'lsa: `"season": null, "updatedAt": null` yoki `updatedAt` mavjud bo'lsa o'sha vaqt.

### 5.2 Admin: o'qish

```http
GET /api/settings/season
Authorization: Bearer <access_token>
```

**Ruxsat:** `SITE_SETTING_VIEW`. Javob 5.1 bilan bir xil.

### 5.3 Admin: o'zgartirish / o'chirish

```http
PUT /api/settings/season
Authorization: Bearer <access_token>
Content-Type: application/json

{ "season": "qish" }
```

O'chirish uchun: `{ "season": null }`

**Ruxsat:** `SITE_SETTING_EDIT`.

**200 OK:**
```json
{
  "message": "Season setting updated",
  "data": { "season": "qish", "updatedAt": "2026-11-27T16:52:00" }
}
```

**Xatoliklar:**
- Token yo'q → `401`
- Ruxsat yo'q → `403`
- Noto'g'ri qiymat → `400`

---

## 6. Kesh

- `GET /api/landing/season` → `@Cacheable(value = CacheNames.SITE_SETTINGS, key = "'season'")`
- `PUT /api/settings/season` → `@CacheEvict(value = CacheNames.SITE_SETTINGS, allEntries = true)`

Redis TTL 30 daqiqa. PUT dan keyin kesh darhol tozalanadi, shuning uchun yangi fasl kutmasdan ko'rinadi.

---

## 7. Audit

- `PUT /api/settings/season` → `@Auditable(action = AuditAction.UPDATE, entity = "SiteSetting")`
- `GET` admin uchun → `@Auditable(action = AuditAction.READ, entity = "SiteSetting")` (ixtiyoriy)

---

## 8. Qabul mezonlari

Quyidagilar ishlashi shart:

```bash
# 1. Public, token kerak emas
curl -s https://new.urspi.uz/api/landing/season
# → 200, data.season

# 2. Tokensiz o'zgartirish
curl -s -o /dev/null -w "%{http_code}\n" -X PUT https://new.urspi.uz/api/settings/season \
  -H "Content-Type: application/json" -d '{"season":"qish"}'
# → 401

# 3. Admin token bilan
curl -s -X PUT https://new.urspi.uz/api/settings/season \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"season":"qish"}'
# → 200

# 4. Noto'g'ri qiymat
curl -s -o /dev/null -w "%{http_code}\n" -X PUT https://new.urspi.uz/api/settings/season \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"season":"invalid"}'
# → 400

# 5. O'chirish
curl -s -X PUT https://new.urspi.uz/api/settings/season \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"season":null}'
# → 200, data.season = null
```

Build va test: `./mvnw test` va `./mvnw compile` xatosiz o'tishi kerak.

---

## 9. Frontend (alohida vazifa)

Backend tayyor bo'lgach frontend'da:
- `localStorage` dagi fasl o'rniga `GET /api/landing/season` chaqiriladi.
- Admin "Tizim fasllari" sahifasida saqlash `PUT /api/settings/season` orqali bo'ladi.
- `season` null bo'lsa effekt o'chiriladi.

---

## 10. AI agent uchun prompt

```text
Spring Boot loyiha (urspi-new-api) da "sayt fasli" global sozlamasini qo'sh.
Hujjat: docs/BACKEND_SEASON_API_PROMPT.md — undagi 1–8 bo'limlarga aniq amal qil.

Muhim:
- Rol emas, permission ishlat: SITE_SETTING_VIEW, SITE_SETTING_EDIT (Resource.SITE_SETTING dan avtomatik yaratiladi).
- Paket: uz.urspi.newurspi.sitesettings. BaseEntity dan meros ol.
- Jadval: site_settings (setting_key UNIQUE, setting_value, updated_by). Migratsiya yo'q — default yozuvni servisda yarat.
- GET /api/landing/season (public), GET/PUT /api/settings/season (admin).
- season: trim+lowercase; qabul: bahor, yoz, kuz, qish, null/"" (o'chirish). Boshqasi → BadRequestException.
- Kesh: CacheNames.SITE_SETTINGS; PUT da allEntries evict.
- Audit: PUT da @Auditable(UPDATE, "SiteSetting").
- RoleDataLoader: ADMIN roliga ham yangi permissionlarni sinxronla.
- Javob: RestApiResponse. Swagger annotatsiyalari qo'sh.
- Oxirida ./mvnw compile va ./mvnw test ishlatib tekshir.
```
