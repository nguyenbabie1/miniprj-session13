package org.example.btthss13.exception;

/**
 * Exception được ném khi không tìm thấy nhân viên theo ID.
 * Được xử lý bởi GlobalExceptionHandler để trả về HTTP 404.
 */
public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(Long id) {
        super("Employee not found with id: " + id);
    }

    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
