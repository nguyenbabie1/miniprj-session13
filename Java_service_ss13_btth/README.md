# 📋 Employee Management RESTful API

> **Môn học:** Java Web Service  
> **Công nghệ:** Java 17, Spring Boot 3.x, Spring Data JPA, MySQL, Spring AOP, SLF4J, JUnit 5, Mockito  
> **Build Tool:** Gradle  
> **IDE:** IntelliJ IDEA

---

## 1. Mô tả đề tài

Hệ thống RESTful API quản lý Nhân viên (Employee Management) cho phép:

- Lấy danh sách toàn bộ nhân viên
- Xem chi tiết thông tin nhân viên theo ID
- Thêm nhân viên mới với ID tự động sinh (MySQL AUTO_INCREMENT)
- Cập nhật toàn bộ thông tin nhân viên
- Xóa nhân viên theo ID
- **AOP Logging** tự động log request controller và kết quả service (3 advice)
- **Structured Logging** với SLF4J phân cấp INFO / WARN / ERROR, ghi ra file
- Dữ liệu lưu trong **MySQL** thông qua **Spring Data JPA**

---

## 2. Cấu trúc thư mục

```
src/
├── main/java/org/example/btthss13/
│   ├── aspect/
│   │   └── LoggingAspect.java              ← AOP: 3 advice (@Before, @AfterReturning, @Around)
│   ├── controller/
│   │   └── EmployeeController.java         ← REST endpoints /api/employees
│   ├── exception/
│   │   ├── EmployeeNotFoundException.java  ← Custom RuntimeException → HTTP 404
│   │   └── GlobalExceptionHandler.java     ← @RestControllerAdvice xử lý lỗi tập trung
│   ├── model/
│   │   └── Employee.java                   ← JPA Entity @Entity @Table("employees")
│   ├── repository/
│   │   └── EmployeeRepository.java         ← Spring Data JPA Repository
│   ├── service/
│   │   └── EmployeeService.java            ← Business logic, gọi Repository
│   └── BtthSs13Application.java            ← Entry point
│
├── main/resources/
│   └── application.properties              ← MySQL, JPA, Logging config
│
└── test/java/org/example/btthss13/
    ├── controller/
    │   └── EmployeeControllerTest.java     ← @WebMvcTest + @MockBean
    └── service/
        └── EmployeeServiceTest.java        ← @ExtendWith(MockitoExtension) + @Mock Repository

postman/
└── EmployeeManagement.postman_collection.json
```

---

## 3. Thiết kế dữ liệu – Entity `Employee`

| Thuộc tính   | Kiểu     | Cột DB        | Mô tả                                      |
|--------------|----------|---------------|--------------------------------------------|
| `id`         | `Long`   | `id` (PK, AI) | Mã định danh, AUTO_INCREMENT bởi MySQL     |
| `fullName`   | `String` | `full_name`   | Họ và tên nhân viên (**NOT NULL**)         |
| `department` | `String` | `department`  | Phòng ban làm việc (**NOT NULL**)          |
| `salary`     | `Double` | `salary`      | Mức lương VNĐ (**phải > 0**)              |

```java
@Entity
@Table(name = "employees")
@JacksonXmlRootElement(localName = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Full name must not be blank")
    @Column(name = "full_name", nullable = false)
    private String fullName;

    @NotBlank(message = "Department must not be blank")
    @Column(name = "department", nullable = false)
    private String department;

    @Positive(message = "Salary must be greater than 0")
    @Column(name = "salary", nullable = false)
    private Double salary;
    // constructor, getter, setter...
}
```

> Hibernate tự động tạo/cập nhật bảng `employees` nhờ `spring.jpa.hibernate.ddl-auto=update`

---

## 4. Cấu hình `application.properties`

```properties
spring.application.name=BtthSS13

# MySQL DataSource
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/ss9_p1?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=doanhtuan70@

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Logging
logging.level.root=INFO
logging.level.org.example.btthss13.controller=DEBUG
logging.level.org.example.btthss13.service=DEBUG
logging.level.org.springframework=WARN
logging.pattern.console=%d{HH:mm:ss} [%level] %logger{36} - %msg%n
logging.file.name=logs/application.log
logging.logback.rollingpolicy.max-file-size=10MB
logging.logback.rollingpolicy.max-history=7
```

---

## 5. API Endpoints

| Method   | Endpoint               | Mô tả                          | Success          | Error             |
|----------|------------------------|--------------------------------|------------------|-------------------|
| `GET`    | `/api/employees`       | Lấy danh sách tất cả nhân viên | `200 OK`         | –                 |
| `GET`    | `/api/employees/{id}`  | Lấy chi tiết theo ID           | `200 OK`         | `404 Not Found`   |
| `POST`   | `/api/employees`       | Thêm nhân viên mới             | `201 Created`    | `400 Bad Request` |
| `PUT`    | `/api/employees/{id}`  | Cập nhật toàn bộ thông tin     | `200 OK`         | `404 Not Found`   |
| `DELETE` | `/api/employees/{id}`  | Xóa nhân viên theo ID          | `204 No Content` | `404 Not Found`   |

---

## 6. Request Body (POST / PUT)

```json
{
  "fullName": "Nguyen Van A",
  "department": "Engineering",
  "salary": 15000000
}
```

> Không cần truyền `id` khi POST — MySQL tự sinh AUTO_INCREMENT.

### Response mẫu – GET /api/employees

```json
[
  { "id": 1, "fullName": "Nguyen Van A", "department": "Engineering", "salary": 15000000.0 },
  { "id": 2, "fullName": "Tran Thi B",  "department": "Marketing",   "salary": 12000000.0 }
]
```

### Response mẫu – 404 Not Found

```json
{ "error": "Employee not found with id: 999" }
```

### Response mẫu – 400 Bad Request

```json
{
  "fullName": "Full name must not be blank",
  "salary": "Salary must be greater than 0"
}
```

---

## 7. AOP Logging – `LoggingAspect.java`

| Advice           | Pointcut          | Hành vi                                          |
|------------------|-------------------|--------------------------------------------------|
| `@Before`        | package controller | Log tên method trước khi thực thi               |
| `@AfterReturning`| package service    | Log kết quả trả về `result.toString()`          |
| `@Around`        | package controller | Đo và log thời gian thực thi (milliseconds)     |

### Ví dụ console log khi gọi `GET /api/employees/999`:

```
14:30:01 [INFO ] o.e.b.aspect.LoggingAspect        - [AOP @Around] START EmployeeController.getEmployeeById()
14:30:01 [INFO ] o.e.b.aspect.LoggingAspect        - [AOP @Before] Calling EmployeeController.getEmployeeById()
14:30:01 [DEBUG] o.e.b.controller.EmployeeController - GET /api/employees/999 called
14:30:01 [DEBUG] o.e.b.service.EmployeeService      - Fetching employee with id: 999
14:30:01 [WARN ] o.e.b.service.EmployeeService      - Employee not found with id: 999
14:30:01 [ERROR] o.e.b.aspect.LoggingAspect        - [AOP @Around] threw exception after 3 ms: Employee not found with id: 999
```

---

## 8. Unit Testing

### 8.1 EmployeeServiceTest – `@ExtendWith(MockitoExtension.class)`

| # | Test Case | Mô tả kỳ vọng |
|---|-----------|---------------|
| 1 | `getAllEmployees_ReturnList` | Trả về danh sách không rỗng khi repository có dữ liệu |
| 2 | `getById_Found` | Trả về đúng Employee khi ID tồn tại |
| 3 | `getById_NotFound_ThrowException` | Ném `EmployeeNotFoundException` khi ID không tồn tại |
| 4 | `addEmployee_Success` | Gọi `repository.save()` và trả về employee có ID |
| 5 | `deleteEmployee_RemovesCorrectElement` | Gọi `repository.delete()` đúng phần tử |

### 8.2 EmployeeControllerTest – `@WebMvcTest` + `@MockBean`

| # | Test Case | Expected |
|---|-----------|----------|
| 1 | `GET /api/employees` | HTTP 200 + JSON array |
| 2 | `GET /api/employees/1` (tìm thấy) | HTTP 200 + JSON object |
| 3 | `GET /api/employees/999` (không tìm thấy) | HTTP 404 + error message |
| 4 | `POST /api/employees` (hợp lệ) | HTTP 201 + JSON object có id |

### Chạy test

```bash
./gradlew test
```

Kết quả tại: `build/reports/tests/test/index.html`

---

## 9. Kiểm thử Postman

> Import file: `postman/EmployeeManagement.postman_collection.json`  
> Base URL: `http://localhost:8080`

---

### Case 1 – GET All Employees

| | |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/employees` |
| **Headers** | `Accept: application/json` |
| **Body** | *(không có)* |
| **Expected Status** | `200 OK` |

**Response mẫu:**
```json
[
  { "id": 1, "fullName": "Nguyen Van A", "department": "Engineering", "salary": 15000000.0 },
  { "id": 2, "fullName": "Tran Thi B",  "department": "Marketing",   "salary": 12000000.0 },
  { "id": 3, "fullName": "Le Van C",    "department": "HR",           "salary": 10000000.0 }
]
```

---

### Case 2 – GET Employee by ID (tìm thấy)

| | |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/employees/1` |
| **Headers** | `Accept: application/json` |
| **Body** | *(không có)* |
| **Expected Status** | `200 OK` |

**Response mẫu:**
```json
{
  "id": 1,
  "fullName": "Nguyen Van A",
  "department": "Engineering",
  "salary": 15000000.0
}
```

---

### Case 3 – GET Employee by ID (không tìm thấy)

| | |
|---|---|
| **Method** | `GET` |
| **URL** | `http://localhost:8080/api/employees/999` |
| **Headers** | `Accept: application/json` |
| **Body** | *(không có)* |
| **Expected Status** | `404 Not Found` |

**Response mẫu:**
```json
{
  "error": "Employee not found with id: 999"
}
```

---

### Case 4 – POST Add New Employee (thành công)

| | |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/employees` |
| **Headers** | `Content-Type: application/json` |
| **Expected Status** | `201 Created` |

**Request Body:**
```json
{
  "fullName": "Nguyen Van A",
  "department": "Engineering",
  "salary": 15000000
}
```

**Response mẫu:**
```json
{
  "id": 4,
  "fullName": "Nguyen Van A",
  "department": "Engineering",
  "salary": 15000000.0
}
```

---

### Case 5 – POST Add Employee (dữ liệu không hợp lệ)

| | |
|---|---|
| **Method** | `POST` |
| **URL** | `http://localhost:8080/api/employees` |
| **Headers** | `Content-Type: application/json` |
| **Expected Status** | `400 Bad Request` |

**Request Body:**
```json
{
  "fullName": "",
  "department": "",
  "salary": -5000
}
```

**Response mẫu:**
```json
{
  "fullName": "Full name must not be blank",
  "department": "Department must not be blank",
  "salary": "Salary must be greater than 0"
}
```

---

### Case 6 – PUT Update Employee (tìm thấy)

| | |
|---|---|
| **Method** | `PUT` |
| **URL** | `http://localhost:8080/api/employees/1` |
| **Headers** | `Content-Type: application/json` |
| **Expected Status** | `200 OK` |

**Request Body:**
```json
{
  "fullName": "Nguyen Van A Updated",
  "department": "DevOps",
  "salary": 20000000
}
```

**Response mẫu:**
```json
{
  "id": 1,
  "fullName": "Nguyen Van A Updated",
  "department": "DevOps",
  "salary": 20000000.0
}
```

---

### Case 7 – PUT Update Employee (không tìm thấy)

| | |
|---|---|
| **Method** | `PUT` |
| **URL** | `http://localhost:8080/api/employees/999` |
| **Headers** | `Content-Type: application/json` |
| **Expected Status** | `404 Not Found` |

**Request Body:**
```json
{
  "fullName": "Ghost Employee",
  "department": "Unknown",
  "salary": 5000000
}
```

**Response mẫu:**
```json
{
  "error": "Employee not found with id: 999"
}
```

---

### Case 8 – DELETE Employee (thành công)

| | |
|---|---|
| **Method** | `DELETE` |
| **URL** | `http://localhost:8080/api/employees/3` |
| **Headers** | *(không cần)* |
| **Body** | *(không có)* |
| **Expected Status** | `204 No Content` |

**Response:** *(body rỗng – chỉ có status 204)*

---

### Case 9 – DELETE Employee (không tìm thấy)

| | |
|---|---|
| **Method** | `DELETE` |
| **URL** | `http://localhost:8080/api/employees/999` |
| **Headers** | `Accept: application/json` |
| **Body** | *(không có)* |
| **Expected Status** | `404 Not Found` |

**Response mẫu:**
```json
{
  "error": "Employee not found with id: 999"
}
```

---

## 10. Chạy ứng dụng

> Đảm bảo MySQL đang chạy tại `localhost:3306` trước khi start.

```bash
# Build và chạy
./gradlew bootRun

# Hoặc build jar rồi chạy
./gradlew build
java -jar build/libs/BtthSS13-0.0.1-SNAPSHOT.jar
```

Server khởi động tại: `http://localhost:8080`  
Database `ss9_p1` và bảng `employees` sẽ tự động được tạo bởi Hibernate.

---

## 11. Dependencies (build.gradle)

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'         // REST API
    implementation 'org.springframework.boot:spring-boot-starter-aop'         // Spring AOP
    implementation 'org.springframework.boot:spring-boot-starter-validation'  // @Valid, @NotBlank
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'    // Spring Data JPA
    implementation 'com.fasterxml.jackson.dataformat:jackson-dataformat-xml'  // @JacksonXmlRootElement
    runtimeOnly    'com.mysql:mysql-connector-j'                               // MySQL Driver
    testImplementation 'org.springframework.boot:spring-boot-starter-test'    // JUnit 5 + Mockito
}
```
