package com.ukg.shiftSwap.repository;

import com.ukg.shiftSwap.entity.Employee;
import com.ukg.shiftSwap.entity.Shift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Long> {

    Optional<Shift> findByEmployeeIdAndShiftDate(Long employeeId,
                                                 LocalDate shiftDate);

    Optional<Shift> findByEmployeeAndShiftDate(Employee employee,
                                               LocalDate shiftDate);
}
