package com.ukg.shiftSwap.repository;

import com.ukg.shiftSwap.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
