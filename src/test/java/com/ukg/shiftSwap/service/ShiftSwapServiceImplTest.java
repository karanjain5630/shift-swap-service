package com.ukg.shiftSwap.service;

import com.ukg.shiftSwap.dto.CreateSwapRequestDto;
import com.ukg.shiftSwap.entity.Employee;
import com.ukg.shiftSwap.entity.Shift;
import com.ukg.shiftSwap.exception.DuplicateSwapRequestException;
import com.ukg.shiftSwap.exception.EmployeeNotFoundException;
import com.ukg.shiftSwap.exception.InvalidSwapRequestException;
import com.ukg.shiftSwap.model.Designation;
import com.ukg.shiftSwap.model.RequestStatus;
import com.ukg.shiftSwap.model.Role;
import com.ukg.shiftSwap.model.ShiftType;
import com.ukg.shiftSwap.repository.EmployeeRepository;
import com.ukg.shiftSwap.repository.ShiftRepository;
import com.ukg.shiftSwap.repository.ShiftSwapRequestRepository;
import com.ukg.shiftSwap.service.impl.ShiftSwapServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

class ShiftSwapServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private ShiftSwapRequestRepository shiftSwapRequestRepository;

    @InjectMocks
    private ShiftSwapServiceImpl shiftSwapService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldThrowExceptionWhenRequesterAndTargetAreSame() {
        CreateSwapRequestDto dto = new CreateSwapRequestDto();
        dto.setRequesterId(1L);
        dto.setTargetEmployeeId(1L);
        dto.setShiftDate(LocalDate.of(2026,7,20));

        Employee employee = Employee.builder()
                        .id(1L)
                        .name("Alice")
                        .role(Role.EMPLOYEE)
                        .designation(Designation.DEVELOPER)
                        .build();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        assertThrows(InvalidSwapRequestException.class, () -> shiftSwapService.createRequest(dto)
        );
    }

    @Test
    void shouldThrowEmployeeNotFoundException() {

        CreateSwapRequestDto dto = new CreateSwapRequestDto();
        dto.setRequesterId(1L);
        dto.setTargetEmployeeId(2L);
        dto.setShiftDate(LocalDate.of(2026, 7, 20));
        when(employeeRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> shiftSwapService.createRequest(dto)
        );
    }

    @Test
    void shouldThrowExceptionForDifferentDesignation() {

        CreateSwapRequestDto dto = new CreateSwapRequestDto();
        dto.setRequesterId(1L);
        dto.setTargetEmployeeId(2L);
        dto.setShiftDate(LocalDate.of(2026, 7, 20));

        Employee requester = Employee.builder()
                .id(1L)
                .name("Alice")
                .role(Role.EMPLOYEE)
                .designation(Designation.DEVELOPER)
                .build();

        Employee target = Employee.builder()
                .id(2L)
                .name("Charlie")
                .role(Role.EMPLOYEE)
                .designation(Designation.SUPPORT)
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(requester));

        when(employeeRepository.findById(2L)).thenReturn(Optional.of(target));

        assertThrows(InvalidSwapRequestException.class, () -> shiftSwapService.createRequest(dto));
    }

    @Test
    void shouldThrowDuplicateRequestException() {

        CreateSwapRequestDto dto = new CreateSwapRequestDto();
        dto.setRequesterId(1L);
        dto.setTargetEmployeeId(2L);
        dto.setShiftDate(LocalDate.of(2026, 7, 20));

        Employee requester = Employee.builder()
                .id(1L)
                .name("Alice")
                .role(Role.EMPLOYEE)
                .designation(Designation.DEVELOPER)
                .build();

        Employee target = Employee.builder()
                .id(2L)
                .name("Bob")
                .role(Role.EMPLOYEE)
                .designation(Designation.DEVELOPER)
                .build();

        Shift requesterShift = Shift.builder()
                .id(1L)
                .employee(requester)
                .shiftDate(LocalDate.of(2026, 7, 20))
                .shiftType(ShiftType.APAC)
                .build();

        Shift targetShift = Shift.builder()
                .id(2L)
                .employee(target)
                .shiftDate(LocalDate.of(2026, 7, 20))
                .shiftType(ShiftType.US)
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(requester));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(target));

        when(shiftRepository.findByEmployeeAndShiftDate(requester, dto.getShiftDate())).thenReturn(Optional.of(requesterShift));

        when(shiftRepository.findByEmployeeAndShiftDate(target, dto.getShiftDate())).thenReturn(Optional.of(targetShift));

        when(shiftSwapRequestRepository.existsByRequesterIdAndTargetEmployeeIdAndShiftDateAndStatus(
                        1L,
                        2L,
                        dto.getShiftDate(),
                        RequestStatus.PENDING))
                .thenReturn(true);

        assertThrows(DuplicateSwapRequestException.class, () -> shiftSwapService.createRequest(dto)
        );
    }

}