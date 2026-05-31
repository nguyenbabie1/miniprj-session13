package org.example.btthss13.controller;

import jakarta.validation.Valid;
import org.example.btthss13.model.Employee;
import org.example.btthss13.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller xử lý các request liên quan đến quản lý nhân viên.
 * Base URL: /api/employees
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * GET /api/employees
     * Lấy danh sách tất cả nhân viên.
     * @return HTTP 200 + List<Employee>
     */
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        logger.info("GET /api/employees called");
        List<Employee> list = employeeService.getAllEmployees();
        return ResponseEntity.ok(list);
    }

    /**
     * GET /api/employees/{id}
     * Lấy chi tiết nhân viên theo ID.
     * @return HTTP 200 + Employee | HTTP 404 nếu không tìm thấy
     */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        logger.info("GET /api/employees/{} called", id);
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    /**
     * POST /api/employees
     * Thêm nhân viên mới, ID tự động sinh.
     * @return HTTP 201 + Employee vừa tạo | HTTP 400 nếu dữ liệu không hợp lệ
     */
    @PostMapping
    public ResponseEntity<Employee> addEmployee(@Valid @RequestBody Employee employee) {
        logger.info("POST /api/employees called with body: {}", employee);
        Employee created = employeeService.addEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/employees/{id}
     * Cập nhật toàn bộ thông tin nhân viên.
     * @return HTTP 200 + Employee sau cập nhật | HTTP 404 nếu không tìm thấy
     */
    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Long id,
                                                    @Valid @RequestBody Employee employee) {
        logger.info("PUT /api/employees/{} called", id);
        Employee updated = employeeService.updateEmployee(id, employee);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/employees/{id}
     * Xóa nhân viên theo ID.
     * @return HTTP 204 No Content | HTTP 404 nếu không tìm thấy
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        logger.info("DELETE /api/employees/{} called", id);
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
