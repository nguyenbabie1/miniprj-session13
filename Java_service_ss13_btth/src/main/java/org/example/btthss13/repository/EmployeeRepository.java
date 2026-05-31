package org.example.btthss13.repository;

import org.example.btthss13.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository cho Employee.
 * Cung cấp sẵn các thao tác CRUD: findAll, findById, save, deleteById...
 * Không cần viết thêm SQL thủ công.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
