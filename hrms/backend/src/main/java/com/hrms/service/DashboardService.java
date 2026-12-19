package com.hrms.service;

import com.hrms.dto.DashboardResponse;
import com.hrms.entity.LeaveStatus;
import com.hrms.entity.Role;
import com.hrms.entity.UserAccount;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.LeaveRequestRepository;
import com.hrms.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRepository;
    private final CurrentUser currentUser;

    public DashboardService(EmployeeRepository employeeRepository,
                            DepartmentRepository departmentRepository,
                            LeaveRequestRepository leaveRepository,
                            CurrentUser currentUser) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRepository = leaveRepository;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public DashboardResponse get() {
        UserAccount user = currentUser.get();
        LocalDate today = LocalDate.now();

        long pending;
        if (user.getRole() == Role.MANAGER && user.getEmployee() != null) {
            pending = leaveRepository.countByStatusAndEmployeeManagerId(LeaveStatus.PENDING, user.getEmployee().getId());
        } else if (user.getRole() == Role.ADMIN || user.getRole() == Role.HR) {
            pending = leaveRepository.countByStatus(LeaveStatus.PENDING);
        } else {
            pending = 0;
        }

        List<DashboardResponse.DepartmentCount> headcount = employeeRepository.headcountByDepartment().stream()
                .map(row -> new DashboardResponse.DepartmentCount((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        return new DashboardResponse(
                employeeRepository.countByActiveTrue(),
                departmentRepository.count(),
                pending,
                leaveRepository.countByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        LeaveStatus.APPROVED, today, today),
                headcount);
    }
}
