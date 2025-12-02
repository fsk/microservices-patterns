# Microservices Patterns

Bu repository, çeşitli microservices pattern'lerinin implementasyonlarını içerir.

## Patterns

### 1. Inbox Pattern
**Konum:** `inbox/`

Inbox Pattern, distributed sistemlerde message idempotency ve eventual consistency sağlamak için kullanılan bir pattern'dir.

**Teknolojiler:**
- Spring Boot 4.0
- RabbitMQ
- PostgreSQL
- Docker Compose

**Yapı:**
- `core-service`: Producer (Para transferi emri gönderir)
- `transfer-service`: Consumer (Transferi gerçekleştirir)

**Özellikler:**
- Idempotency: `message_id` Primary Key ile garanti edilir
- Eventual Consistency: Mesajlar asenkron işlenir
- Transaction Safety: Consumer'da transaction içinde inbox'a kayıt yapılır
- Optimistic Locking: `version` alanı ile desteklenir

Detaylı bilgi için: [inbox/README.md](inbox/README.md)

## Kurulum

### Gereksinimler
- Java 21
- Docker & Docker Compose
- Maven 3.8+

### Çalıştırma

Her pattern için kendi README dosyasına bakın.

## Katkıda Bulunma

Yeni pattern'ler eklemek için:
1. Yeni bir klasör oluşturun (örn: `outbox/`)
2. Pattern implementasyonunuzu ekleyin
3. README.md dosyasını güncelleyin

