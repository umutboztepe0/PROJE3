package com.hrms.service;

import com.hrms.dto.DepartmentRequest;
import com.hrms.dto.DepartmentResponse;
import com.hrms.entity.Department;
import com.hrms.exception.BusinessException;
import com.hrms.exception.NotFoundException;
import com.hrms.repository.DepartmentRepository;
import com.hrms.repository.EmployeeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> list() {
        return departmentRepository.findAll(Sort.by("name")).stream().map(DepartmentResponse::of).toList();
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessException("Bu isimde bir departman zaten var");
        }
        Department d = new Department();
        d.setName(request.name().trim());
        d.setDescription(request.description());
        return DepartmentResponse.of(departmentRepository.save(d));
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department d = departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Departman bulunamadı: " + id));
        String newName = request.name().trim();
        if (!d.getName().equalsIgnoreCase(newName) && departmentRepository.existsByNameIgnoreCase(newName)) {
            throw new BusinessException("Bu isimde bir departman zaten var");
        }
        d.setName(newName);
        d.setDescription(request.description());
        return DepartmentResponse.of(d);
    }

    @Transactional
    public void delete(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new NotFoundException("Departman bulunamadı: " + id);
        }
        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BusinessException("Departmanda personel olduğu için silinemez");
        }
        departmentRepository.deleteById(id);
    }
}
