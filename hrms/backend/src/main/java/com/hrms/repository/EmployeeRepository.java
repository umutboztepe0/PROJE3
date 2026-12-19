package com.hrms.repository;

import com.hrms.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDepartmentId(Long departmentId);

    long countByActiveTrue();

    List<Employee> findByActiveTrue();

    /** q boş string olabilir (null geçilmemeli; PostgreSQL parametre tipi hatası verir). */
    @Query("""
            select e from Employee e
            where e.active = true
              and (lower(e.firstName) like lower(concat('%', :q, '%'))
                or lower(e.lastName) like lower(concat('%', :q, '%'))
                or lower(e.email) like lower(concat('%', :q, '%')))
            """)
    Page<Employee> search(@Param("q") String q, Pageable pageable);

    @Query("""
            select e.department.name, count(e) from Employee e
            where e.active = true and e.department is not null
            group by e.department.name
            order by count(e) desc
            """)
    List<Object[]> headcountByDepartment();
}
