# PHÂN TÍCH BÀI 5 - TRẠM GÁC LỖI AOP & LOG STRUCTURED JSON/MDC

## 1. Vấn đề hiện tại

Trong kiến trúc Microservices, một request có thể đi qua nhiều tầng như Controller, Service, Repository. Nếu mỗi tầng đều tự try-catch và in log, một lỗi duy nhất có thể bị ghi nhiều lần.

Điều này gây ra:

- Log spam: một lỗi bị ghi lặp lại ở nhiều nơi.
- Khó truy vết: không biết log nào thuộc request nào.
- Khó phân tích bằng hệ thống monitor như ELK hoặc Datadog.
- Tốn dung lượng lưu trữ log.
- Làm nhiễu dashboard cảnh báo lỗi.

## 2. Vì sao JSON log tốt hơn Text log khi đưa lên ELK/Datadog?

- JSON log có cấu trúc rõ ràng theo từng field như `timestamp`, `level`, `message`, `requestId`, `errorCode`, `logger`. Nhờ đó ELK/Datadog có thể parse tự động và lọc log theo từng trường, ví dụ lọc tất cả lỗi có `level=ERROR` hoặc tìm toàn bộ log có cùng `requestId`.

- JSON log dễ dùng cho dashboard và cảnh báo tự động. Hệ thống monitor có thể thống kê số lỗi theo thời gian, nhóm lỗi theo service, vẽ biểu đồ lỗi theo `errorCode`, trong khi text log thường chỉ là chuỗi thô khó phân tích chính xác.

## 3. Vai trò của MDC

MDC là viết tắt của Mapped Diagnostic Context. MDC cho phép gắn thêm dữ liệu ngữ cảnh vào log, ví dụ `requestId`.

Khi một lỗi xảy ra, Aspect tạo requestId:

```java
MDC.put("requestId", UUID.randomUUID().toString());

Sau đó mọi log trong cùng ngữ cảnh có thể mang theo requestId. Khi log xong cần gọi:

MDC.clear();

để tránh request sau dùng nhầm requestId của request trước.

4. Giải pháp

Dùng AOP với @AfterThrowing để bắt lỗi tại tầng Service, ghi log lỗi đúng một lần duy nhất.

Không đặt try-catch logging ở Controller, Service, Repository.

Dùng MDC để gắn requestId vào log.

Dùng cấu hình structured logging để log xuất ra định dạng JSON, giúp ELK/Datadog dễ phân tích.


---

# 2. Thêm dependency AOP

Nếu dùng Maven, thêm vào `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>

Nếu dùng Gradle:

implementation 'org.springframework.boot:spring-boot-starter-aop'
3. OrderService.java

Ví dụ service phát sinh lỗi:

package com.example.demo.service;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    public void createOrder() {
        // Giả lập lỗi
        throw new RuntimeException("Đứt kết nối DB!");
    }
}

Trong OrderService không try-catch, không System.out.println(), không e.printStackTrace().