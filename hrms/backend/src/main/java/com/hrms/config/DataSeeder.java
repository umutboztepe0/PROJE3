package com.hrms.config;

import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.entity.LeaveRequest;
import com.hrms.entity.LeaveStatus;
import com.hrms.entity.LeaveType;
import com.hrms.entity.Role;
import com.hrms.entity.UserAccount;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.EmployeeRepository;
import com.hrms.repository.LeaveRequestRepository;
import com.hrms.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/** app.seed-data=true iken veritabanı boşsa demo veri yükler. Yalnızca geliştirme/demo içindir. */
@Component
@ConditionalOnProperty(name = "app.seed-data", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final DepartmentRepository departments;
    private final EmployeeRepository employees;
    private final UserRepository users;
    private final LeaveRequestRepository leaves;
    private final PasswordEncoder encoder;

    public DataSeeder(DepartmentRepository departments, EmployeeRepository employees, UserRepository users,
                      LeaveRequestRepository leaves, PasswordEncoder encoder) {
        this.departments = departments;
        this.employees = employees;
        this.users = users;
        this.leaves = leaves;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }

        Department it = dept("Yazılım Geliştirme", "Ürün geliştirme ekipleri");
        Department hr = dept("İnsan Kaynakları", "İşe alım, özlük ve bordro");
        Department fin = dept("Finans", "Muhasebe ve bütçe");

        Employee admin = emp("Ayşe", "Yılmaz", "ayse.yilmaz@sirket.com", "Genel Müdür Yrd.", hr, null, "95000", 2018);
        Employee hrUser = emp("Mehmet", "Demir", "mehmet.demir@sirket.com", "İK Uzmanı", hr, admin, "48000", 2020);
        Employee manager = emp("Elif", "Kaya", "elif.kaya@sirket.com", "Yazılım Takım Lideri", it, admin, "85000", 2019);
        Employee dev1 = emp("Can", "Öztürk", "can.ozturk@sirket.com", "Kıdemli Yazılım Mühendisi", it, manager, "70000", 2021);
        Employee dev2 = emp("Zeynep", "Arslan", "zeynep.arslan@sirket.com", "Yazılım Mühendisi", it, manager, "52000", 2023);
        emp("Burak", "Şahin", "burak.sahin@sirket.com", "Muhasebe Uzmanı", fin, admin, "46000", 2022);

        account("admin", "Admin123!", Role.ADMIN, admin);
        account("ik", "Hr123456!", Role.HR, hrUser);
        account("mudur", "Manager123!", Role.MANAGER, manager);
        account("calisan", "Employee123!", Role.EMPLOYEE, dev1);
        account("calisan2", "Employee123!", Role.EMPLOYEE, dev2);

        // Örnek bekleyen izin talebi (hafta içi bir tarih aralığı)
        LocalDate start = nextMonday(LocalDate.now().plusWeeks(2));
        LeaveRequest l = new LeaveRequest();
        l.setEmployee(dev2);
        l.setType(LeaveType.ANNUAL);
        l.setStartDate(start);
        l.setEndDate(start.plusDays(4));
        l.setDays(5);
        l.setReason("Yıllık tatil");
        l.setStatus(LeaveStatus.PENDING);
        leaves.save(l);

        log.info("Demo veriler yüklendi. Kullanıcılar: admin, ik, mudur, calisan, calisan2");
    }

    private static LocalDate nextMonday(LocalDate from) {
        LocalDate d = from;
        while (d.getDayOfWeek().getValue() != 1) {
            d = d.plusDays(1);
        }
        return d;
    }

    private Department dept(String name, String description) {
        Department d = new Department();
        d.setName(name);
        d.setDescription(description);
        return departments.save(d);
    }

    private Employee emp(String first, String last, String email, String title, Department d,
                         Employee manager, String salary, int hireYear) {
        Employee e = new Employee();
        e.setFirstName(first);
        e.setLastName(last);
        e.setEmail(email);
        e.setTitle(title);
        e.setDepartment(d);
        e.setManager(manager);
        e.setGrossSalary(new BigDecimal(salary));
        e.setHireDate(LocalDate.of(hireYear, 3, 1));
        e.setAnnualLeaveDays(hireYear <= 2021 ? 20 : 14);
        return employees.save(e);
    }

    private void account(String username, String rawPassword, Role role, Employee employee) {
        UserAccount u = new UserAccount();
        u.setUsername(username);
        u.setPassword(encoder.encode(rawPassword));
        u.setRole(role);
        u.setEmployee(employee);
        users.save(u);
    }
}
