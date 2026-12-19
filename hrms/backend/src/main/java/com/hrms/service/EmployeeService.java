package com.hrms.service;

import com.hrms.dto.EmployeeRequest;
import com.hrms.dto.EmployeeResponse;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.entity.Role;
import com.hrms.entity.UserAccount;
import com.hrms.exception.BusinessException;
import com.hrms.exception.NotFoundException;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.UserRepository;
import com.hrms.security.CurrentUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           CurrentUser currentUser) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> search(String query, Pageable pageable) {
        boolean showSalary = canSeeSalary();
        String q = query == null ? "" : query.trim();
        return employeeRepository.search(q, pageable).map(e -> EmployeeResponse.of(e, showSalary));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(Long id) {
        return EmployeeResponse.of(find(id), canSeeSalary());
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest r) {
        if (employeeRepository.existsByEmailIgnoreCase(r.email())) {
            throw new BusinessException("Bu e-posta ile kayıtlı bir personel zaten var");
        }

        Employee e = new Employee();
        apply(e, r);
        e = employeeRepository.save(e);

        if (r.username() != null && !r.username().isBlank()) {
            createAccount(e, r);
        }
        return EmployeeResponse.of(e, canSeeSalary());
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest r) {
        Employee e = find(id);
        if (!e.getEmail().equalsIgnoreCase(r.email()) && employeeRepository.existsByEmailIgnoreCase(r.email())) {
            throw new BusinessException("Bu e-posta ile kayıtlı bir personel zaten var");
        }
        if (r.managerId() != null && r.managerId().equals(id)) {
            throw new BusinessException("Personel kendi yöneticisi olamaz");
        }
        apply(e, r);
        return EmployeeResponse.of(e, canSeeSalary());
    }

    /** Mantıksal silme: kayıt korunur, personel pasif yapılır ve hesabı kapatılır. */
    @Transactional
    public void deactivate(Long id) {
        Employee e = find(id);
        e.setActive(false);
        userRepository.findByEmployeeId(id).ifPresent(u -> u.setEnabled(false));
    }

    private void createAccount(Employee employee, EmployeeRequest r) {
        if (r.password() == null || r.password().isBlank()) {
            throw new BusinessException("Kullanıcı hesabı için parola zorunludur");
        }
        if (userRepository.existsByUsername(r.username())) {
            throw new BusinessException("Bu kullanıcı adı zaten kullanılıyor");
        }
        Role role = r.role() != null ? r.role() : Role.EMPLOYEE;
        if (role == Role.ADMIN && !currentUser.hasRole(Role.ADMIN)) {
            throw new AccessDeniedException("Yalnızca ADMIN, ADMIN hesabı oluşturabilir");
        }
        UserAccount account = new UserAccount();
        account.setUsername(r.username());
        account.setPassword(passwordEncoder.encode(r.password()));
        account.setRole(role);
        account.setEmployee(employee);
        userRepository.save(account);
    }

    private void apply(Employee e, EmployeeRequest r) {
        e.setFirstName(r.firstName().trim());
        e.setLastName(r.lastName().trim());
        e.setEmail(r.email().trim().toLowerCase());
        e.setPhone(r.phone());
        e.setTitle(r.title());
        e.setHireDate(r.hireDate());
        e.setGrossSalary(r.grossSalary());
        if (r.annualLeaveDays() != null) {
            e.setAnnualLeaveDays(r.annualLeaveDays());
        }

        Department dept = null;
        if (r.departmentId() != null) {
            dept = departmentRepository.findById(r.departmentId())
                    .orElseThrow(() -> new NotFoundException("Departman bulunamadı: " + r.departmentId()));
        }
        e.setDepartment(dept);

        Employee manager = null;
        if (r.managerId() != null) {
            manager = find(r.managerId());
        }
        e.setManager(manager);
    }

    private Employee find(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Personel bulunamadı: " + id));
    }

    private boolean canSeeSalary() {
        return currentUser.hasRole(Role.ADMIN, Role.HR);
    }
}
