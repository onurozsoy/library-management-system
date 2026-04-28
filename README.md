# 📚 Library Management System

Bu proje, bir kütüphane yönetim sistemi için geliştirilmiş **Spring Boot + React** tabanlı bir uygulamadır.
Kullanıcılar kitap ödünç alabilir, iade edebilir ve rezervasyon yapabilir. Admin kullanıcılar ise sistem yönetimi işlemlerini gerçekleştirebilir.

---

## 🚀 Kullanılan Teknolojiler

### Backend

* Java 21
* Spring Boot 3.x
* Spring Data JPA
* Spring Security + JWT
* PostgreSQL
* Flyway (DB migration)

### Frontend

* React (Vite)

### DevOps

* Docker & Docker Compose

---

## 🧠 Sistem Özellikleri

### 👤 Kullanıcı

* Kitapları listeleme
* Kitap ödünç alma
* Kitap iade etme
* Kitap rezervasyonu yapma
* Kendi ödünç aldığı kitapları görüntüleme

### 👨‍💼 Admin

* Kullanıcıyı block/unblock etme
* Kullanıcıyı soft delete etme
* Kitap ekleme
* Kitap silme (aktif borrow/reservation varsa engellenir)

---

## 🔄 İş Kuralları

* Aynı kitabın birden fazla kopyası olabilir
* Kitaplar **kopya (BookCopy)** bazlı yönetilir
* Rezervasyonlar **FIFO (First Come First Serve)** mantığıyla çalışır
* Kullanıcı:

  * aktif borrow veya rezervasyonu varsa **blocklanamaz / silinemez**
* Kitap:

  * aktif borrow veya rezervasyonu varsa **silinemez**
* İade edilen kitap:

  * sıradaki kullanıcıya otomatik atanır (varsa)

---

## 🔐 Güvenlik

* JWT tabanlı authentication
* Role-based authorization (USER / ADMIN)
* Kritik işlemlerde **Pessimistic Locking** kullanıldı

---

## ⚙️ Kurulum

### 1. PostgreSQL başlat

```bash
docker-compose up -d
```

---

### 2. Backend çalıştır

```bash
./mvnw spring-boot:run
```

---

### 3. Frontend çalıştır

```bash
cd library-ui
npm install
npm run dev
```

---

## 🌐 Endpoint Örnekleri

### Auth

```
POST /api/auth/login
```

### Books

```
GET /api/books
POST /api/books
DELETE /api/books/{id}
```

### Borrow

```
POST /api/borrows/{bookId}
POST /api/borrows/return/{borrowId}
GET /api/borrows/me
```

### Reservation

```
POST /api/reservations/{bookId}
```

### Admin

```
PATCH /api/users/{id}/block
PATCH /api/users/{id}/unblock
DELETE /api/users/{id}
```

---

## 🗄️ Veritabanı

* PostgreSQL kullanılmıştır
* Migration işlemleri **Flyway** ile yönetilmektedir
* Schema otomatik oluşturulmaz (`ddl-auto: validate`)

---

## 📊 Use Case

Sistem iki ana actor içerir:

* User → Borrow / Return / Reserve
* Admin → Manage Users / Manage Books

---

## 🎯 Notlar

* Proje **monolithic architecture** ile geliştirilmiştir
* N+1 problemleri **join fetch / entity graph** ile çözülmüştür
* Concurrency senaryoları göz önünde bulundurulmuştur

---

## 👨‍💻 Geliştirici

Onur

---
