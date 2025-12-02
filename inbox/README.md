# Inbox Pattern Implementation

Bu proje, Inbox Pattern'in Spring Boot ve RabbitMQ kullanılarak uygulandığı bir multi-module Maven projesidir.

## Proje Yapısı

### 1. core-service (Producer)
**Bankacılık Core Sistemi** - Para transferi emri gönderir.

- RabbitMQ üzerinden mesaj gönderir
- `transfer-queue` kuyruğuna mesaj publish eder

### 2. transfer-service (Consumer)
**Transfer Servisi** - Transferi gerçekleştirir.

- RabbitMQ'dan mesaj alır (Ingestion Phase)
- Inbox tablosuna kaydeder
- Asenkron olarak işler (Execution Phase)
- PostgreSQL veritabanı kullanır

## Teknik Özellikler

- **Idempotency**: `message_id` Primary Key ile garanti edilir
- **Eventual Consistency**: Mesajlar asenkron işlenir
- **Transaction Safety**: Consumer'da transaction içinde inbox'a kayıt yapılır
- **Optimistic Locking**: `version` alanı ile desteklenir

## Çalıştırma

### Gereksinimler
- Java 21
- Docker & Docker Compose

### Docker Compose ile Servisleri Başlatma

```bash
# Tüm servisleri başlat (PostgreSQL ve RabbitMQ)
docker-compose up -d

# Servisleri durdur
docker-compose down

# Servisleri durdur ve volume'ları sil
docker-compose down -v
```

### Port Yapılandırması

- **PostgreSQL (core-service)**: `localhost:6542` → `coredb`
- **PostgreSQL (transfer-service)**: `localhost:6543` → `transferdb`
- **RabbitMQ AMQP**: `localhost:5673` (default 5672 yerine)
- **RabbitMQ Management UI**: `http://localhost:15673` (default 15672 yerine)

### Modülleri Çalıştırma

```bash
# Core Service (Producer)
cd core-service
mvn spring-boot:run

# Transfer Service (Consumer)
cd transfer-service
mvn spring-boot:run
```

## Veritabanı Şeması

```sql
CREATE TABLE inbox (
    message_id VARCHAR(255) PRIMARY KEY,
    payload JSONB NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT NOW(),
    version INT DEFAULT 0
);
```

