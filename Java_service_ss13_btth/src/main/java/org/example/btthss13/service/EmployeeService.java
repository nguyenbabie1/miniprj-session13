package org.example.btthss13.service;

import org.example.btthss13.exception.EmployeeNotFoundException;
import org.example.btthss13.model.Employee;
import org.example.btthss13.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service xử lý nghiệp vụ quản lý nhân viên.
 * Sử dụng EmployeeRepository (Spring Data JPA) để thao tác với MySQL.
 * ID tự động sinh bởi database (AUTO_INCREMENT).
 */
@Service
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;

    // Constructor injection
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Lấy toàn bộ danh sách nhân viên từ database.
     * @return List<Employee>
     */
    public List<Employee> getAllEmployees() {
        logger.info("Fetching all employees from database");
        List<Employee> employees = employeeRepository.findAll();
        logger.info("Total employees found: {}", employees.size());
        return employees;
    }

    /**
     * Lấy thông tin nhân viên theo ID.
     * @param id ID nhân viên
     * @return Employee nếu tìm thấy
     * @throws EmployeeNotFoundException nếu không tìm thấy
     */
    public Employee getEmployeeById(Long id) {
        logger.info("Fetching employee with id: {}", id);
        return employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found with id: {}", id);
                    return new EmployeeNotFoundException(id);
                });
    }

    /**
     * Thêm nhân viên mới vào database. ID tự động sinh bởi MySQL.
     * @param employee Thông tin nhân viên (không cần truyền ID)
     * @return Employee vừa được lưu (có ID từ database)
     */
    public Employee addEmployee(Employee employee) {
        logger.info("Adding new employee: {}", employee);
        Employee saved = employeeRepository.save(employee);
        logger.info("Employee saved with id: {}", saved.getId());
        return saved;
    }

    /**
     * Cập nhật toàn bộ thông tin nhân viên theo ID.
     * @param id      ID nhân viên cần cập nhật
     * @param updated Thông tin mới
     * @return Employee sau khi cập nhật
     * @throws EmployeeNotFoundException nếu không tìm thấy
     */
    public Employee updateEmployee(Long id, Employee updated) {
        logger.info("Updating employee with id: {}", id);
        Employee existing = getEmployeeById(id);
        existing.setFullName(updated.getFullName());
        existing.setDepartment(updated.getDepartment());
        existing.setSalary(updated.getSalary());
        Employee saved = employeeRepository.save(existing);
        logger.info("Employee updated: {}", saved);
        return saved;
    }

    /**
     * Xóa nhân viên theo ID khỏi database.
     * @param id ID nhân viên cần xóa
     * @throws EmployeeNotFoundException nếu không tìm thấy
     */
    public void deleteEmployee(Long id) {
        logger.info("Deleting employee with id: {}", id);
        // Kiểm tra tồn tại trước khi xóa → ném 404 nếu không có
        Employee employee = getEmployeeById(id);
        employeeRepository.delete(employee);
        logger.info("Employee with id: {} deleted successfully", id);
    }
}
