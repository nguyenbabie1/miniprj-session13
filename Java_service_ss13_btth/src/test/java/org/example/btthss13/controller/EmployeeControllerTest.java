package org.example.btthss13.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.btthss13.exception.EmployeeNotFoundException;
import org.example.btthss13.exception.GlobalExceptionHandler;
import org.example.btthss13.model.Employee;
import org.example.btthss13.service.EmployeeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit Test cho EmployeeController.
 * @WebMvcTest chỉ load Controller layer, không load JPA/DataSource.
 * @MockBean EmployeeService để giả lập tầng service.
 */
@WebMvcTest(EmployeeController.class)
@Import(GlobalExceptionHandler.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    // -------------------------------------------------------
    // Test case 1: GET /api/employees → HTTP 200 + JSON list
    // -------------------------------------------------------
    @Test
    @DisplayName("TC1 - GET /api/employees: trả về HTTP 200 và danh sách JSON")
    void getAllEmployees_Returns200AndList() throws Exception {
        List<Employee> mockList = List.of(
                new Employee(1L, "Nguyen Van A", "Engineering", 15000000.0),
                new Employee(2L, "Tran Thi B",  "Marketing",   12000000.0)
        );
        when(employeeService.getAllEmployees()).thenReturn(mockList);

        mockMvc.perform(get("/api/employees")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fullName").value("Nguyen Van A"))
                .andExpect(jsonPath("$[1].department").value("Marketing"));
    }

    // -------------------------------------------------------
    // Test case 2: GET /api/employees/{id} → HTTP 200 khi tìm thấy
    // -------------------------------------------------------
    @Test
    @DisplayName("TC2 - GET /api/employees/{id}: trả về HTTP 200 khi tìm thấy")
    void getEmployeeById_Found_Returns200() throws Exception {
        Employee mock = new Employee(1L, "Nguyen Van A", "Engineering", 15000000.0);
        when(employeeService.getEmployeeById(1L)).thenReturn(mock);

        mockMvc.perform(get("/api/employees/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Nguyen Van A"))
                .andExpect(jsonPath("$.department").value("Engineering"))
                .andExpect(jsonPath("$.salary").value(15000000.0));
    }

    // -------------------------------------------------------
    // Test case 3: GET /api/employees/{id} → HTTP 404 khi không tìm thấy
    // -------------------------------------------------------
    @Test
    @DisplayName("TC3 - GET /api/employees/{id}: trả về HTTP 404 khi không tìm thấy")
    void getEmployeeById_NotFound_Returns404() throws Exception {
        when(employeeService.getEmployeeById(999L))
                .thenThrow(new EmployeeNotFoundException(999L));

        mockMvc.perform(get("/api/employees/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Employee not found with id: 999"));
    }

    // -------------------------------------------------------
    // Test case 4: POST /api/employees → HTTP 201 sau khi tạo thành công
    // -------------------------------------------------------
    @Test
    @DisplayName("TC4 - POST /api/employees: trả về HTTP 201 sau khi tạo thành công")
    void addEmployee_Returns201() throws Exception {
        Employee input   = new Employee(null, "Le Van C", "HR", 10000000.0);
        Employee created = new Employee(4L,   "Le Van C", "HR", 10000000.0);

        when(employeeService.addEmployee(any(Employee.class))).thenReturn(created);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.fullName").value("Le Van C"))
                .andExpect(jsonPath("$.department").value("HR"));
    }
}
