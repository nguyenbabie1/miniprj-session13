package org.example.btthss13.service;

import org.example.btthss13.exception.EmployeeNotFoundException;
import org.example.btthss13.model.Employee;
import org.example.btthss13.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Test cho EmployeeService.
 * Dùng @Mock EmployeeRepository để giả lập tầng database.
 * Dùng @InjectMocks để inject mock vào EmployeeService.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee sampleEmployee;

    @BeforeEach
    void setUp() {
        sampleEmployee = new Employee(1L, "Nguyen Van A", "Engineering", 15000000.0);
    }

    // -------------------------------------------------------
    // Test case 1: getAllEmployees_ReturnList
    // -------------------------------------------------------
    @Test
    @DisplayName("TC1 - getAllEmployees: trả về danh sách không rỗng khi có dữ liệu")
    void getAllEmployees_ReturnList() {
        List<Employee> mockList = List.of(
                sampleEmployee,
                new Employee(2L, "Tran Thi B", "Marketing", 12000000.0)
        );
        when(employeeRepository.findAll()).thenReturn(mockList);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
        verify(employeeRepository, times(1)).findAll();
    }

    // -------------------------------------------------------
    // Test case 2: getById_Found
    // -------------------------------------------------------
    @Test
    @DisplayName("TC2 - getById: trả về đúng Employee khi ID tồn tại")
    void getById_Found() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));

        Employee result = employeeService.getEmployeeById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Nguyen Van A", result.getFullName());
        assertEquals("Engineering", result.getDepartment());
        verify(employeeRepository, times(1)).findById(1L);
    }

    // -------------------------------------------------------
    // Test case 3: getById_NotFound_ThrowException
    // -------------------------------------------------------
    @Test
    @DisplayName("TC3 - getById: ném EmployeeNotFoundException khi ID không tồn tại")
    void getById_NotFound_ThrowException() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        EmployeeNotFoundException ex = assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(999L)
        );

        assertTrue(ex.getMessage().contains("999"));
        verify(employeeRepository, times(1)).findById(999L);
    }

    // -------------------------------------------------------
    // Test case 4: addEmployee_Success
    // -------------------------------------------------------
    @Test
    @DisplayName("TC4 - addEmployee: thêm thành công và trả về employee vừa tạo")
    void addEmployee_Success() {
        Employee input   = new Employee(null, "Pham Van D", "Finance", 18000000.0);
        Employee saved   = new Employee(4L,   "Pham Van D", "Finance", 18000000.0);

        when(employeeRepository.save(any(Employee.class))).thenReturn(saved);

        Employee result = employeeService.addEmployee(input);

        assertNotNull(result);
        assertEquals(4L, result.getId());
        assertEquals("Pham Van D", result.getFullName());
        assertEquals("Finance", result.getDepartment());
        assertEquals(18000000.0, result.getSalary());
        verify(employeeRepository, times(1)).save(input);
    }

    // -------------------------------------------------------
    // Test case 5: deleteEmployee_RemovesCorrectElement
    // -------------------------------------------------------
    @Test
    @DisplayName("TC5 - deleteEmployee: gọi delete đúng phần tử khi ID hợp lệ")
    void deleteEmployee_RemovesCorrectElement() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(sampleEmployee));
        doNothing().when(employeeRepository).delete(sampleEmployee);

        employeeService.deleteEmployee(1L);

        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).delete(sampleEmployee);
    }
}
