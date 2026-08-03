# Pharmacy Redis Lab

Project Spring Boot chứa chung 4 bài:

1. Cache-aside với `@Cacheable`.
2. TTL 60 phút và đồng bộ cache với `@CacheEvict`.
3. Redis Pub/Sub trên channel `pharmacy-alerts`.
4. Distributed Lock bằng Redisson `RLock` để chống bán âm kho.

## Công nghệ

- Java 17
- Spring Boot 3.5.9
- Spring Data JPA
- Spring Data Redis
- PostgreSQL 16
- Redis 7.4
- Redisson 4.5.0
- Maven Wrapper

## 1. Khởi động Redis và PostgreSQL

Cài Docker Desktop, mở terminal tại thư mục project rồi chạy:

```bash
docker compose up --build -d
```

Kiểm tra:

```bash
docker compose ps
```

## 2. Chạy project

Cách nhanh nhất: lệnh Docker ở bước 1 đã chạy luôn ứng dụng tại `http://localhost:8080`.

Muốn chạy code trực tiếp trong IntelliJ thì chỉ bật PostgreSQL và Redis bằng:

```bash
docker compose up -d postgres redis
```

Sau đó chạy bằng Maven Wrapper.

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Ứng dụng chạy tại `http://localhost:8080`.

## 3. Bài khá 1 - Redis Cache

Annotation chính:

```java
@Cacheable(value = "medicines", key = "#id")
public Medicine getMedicineById(Long id) { ... }
```

Gọi hai lần:

```http
GET /api/medicines/1
```

- Lần 1: Console xuất hiện `CACHE MISS` và câu SQL.
- Lần 2: không chạy thân phương thức, không có SQL, dữ liệu lấy từ Redis.

Kiểm tra key:

```bash
docker exec -it pharmacy-redis redis-cli KEYS "medicines*"
docker exec -it pharmacy-redis redis-cli TTL "medicines::1"
```

## 4. Bài khá 2 - TTL và xóa cache khi update

Cache `medicines` được cấu hình TTL 60 phút trong `RedisCacheConfig` và `application.properties`.

Annotation update:

```java
@CacheEvict(value = "medicines", key = "#medicine.id")
public Medicine updateMedicine(Medicine medicine) { ... }
```

Quy trình:

1. `GET /api/medicines/1` lần đầu: có SQL.
2. Gọi lại: không SQL.
3. Update:

```http
PUT /api/medicines/1
Content-Type: application/json

{
  "name": "Panadol Extra",
  "price": 32000,
  "stock": 1
}
```

4. Kiểm tra key đã mất:

```bash
docker exec -it pharmacy-redis redis-cli KEYS "medicines*"
```

5. Gọi `GET /api/medicines/1` lần nữa: SQL xuất hiện trở lại và cache được nạp giá mới.

## 5. Bài giỏi 3 - Redis Pub/Sub

Nhập 100 hộp:

```http
POST /api/medicines/1/import
Content-Type: application/json

{
  "quantity": 100
}
```

Publisher gửi JSON lên channel `pharmacy-alerts`, ví dụ:

```json
{
  "type": "IMPORT",
  "message": "Đã nhập 100 hộp Panadol Extra",
  "createdAt": "2026-08-03T10:00:00Z"
}
```

Subscriber sẽ in message ra Console ngay lập tức.

Có thể mở một Redis subscriber thủ công trước khi gọi API:

```bash
docker exec -it pharmacy-redis redis-cli SUBSCRIBE pharmacy-alerts
```

## 6. Bài giỏi 4 - Distributed Lock

Service dùng:

```java
RLock lock = redissonClient.getLock("lock:medicine:" + medicineId);
boolean acquired = lock.tryLock(3, 5, TimeUnit.SECONDS);
```

Chuẩn bị kho còn đúng 1 hộp:

```http
POST /api/medicines/1/stock/reset?stock=1
```

Chạy hai nhân viên đồng thời:

```http
POST /api/medicines/1/sell/demo-concurrent?quantity=1
```

Kết quả mong đợi:

- Một nhân viên: `success=true`, mua thành công.
- Nhân viên còn lại: `success=false`, hết hàng.
- Tồn kho cuối cùng bằng `0`, không bị âm.

## 7. File test nhanh

Mở file `requests.http` bằng IntelliJ IDEA Ultimate hoặc dùng Postman/cURL.

## 8. Cấu trúc quan trọng

```text
config/
  RedisCacheConfig.java       TTL + JSON serializer
  RedisPubSubConfig.java      Channel + listener container
  RedissonConfig.java         RedissonClient
service/
  MedicineService.java        @Cacheable và @CacheEvict
  MedicineImportService.java  Nhập hàng + publish
  PharmacyAlertPublisher.java Producer
  PharmacyAlertSubscriber.java Consumer
  MedicineSaleService.java    Distributed lock
controller/
  MedicineController.java     REST API + demo hai luồng
```

## 9. Dừng hệ thống

```bash
docker compose down
```

Xóa luôn dữ liệu PostgreSQL và Redis:

```bash
docker compose down -v
```
