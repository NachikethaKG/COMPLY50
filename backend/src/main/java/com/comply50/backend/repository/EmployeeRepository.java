package com.comply50.backend.repository;

import com.comply50.backend.model.Employee;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
	Optional<Employee> findByEmployeeId(String employeeId);
	void deleteByEmployeeId(String employeeId);
}
