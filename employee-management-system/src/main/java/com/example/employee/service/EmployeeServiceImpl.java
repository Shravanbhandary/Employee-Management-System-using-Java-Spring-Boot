package com.example.employee.service;

import com.example.employee.dto.EmployeeDTO;
import com.example.employee.entity.Employee;
import com.example.employee.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public EmployeeDTO addEmployee(EmployeeDTO dto) {
        Employee employee = toEntity(dto);
        employee.setEmpNo(null);
        return toDto(repository.save(employee));
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public EmployeeDTO getEmployeeById(Integer empNo) {
        return toDto(findEmployee(empNo));
    }

    @Override
    public EmployeeDTO updateEmployee(Integer empNo, EmployeeDTO dto) {
        Employee employee = findEmployee(empNo);
        employee.setEmpName(dto.getEmpName());
        employee.setDoj(dto.getDoj());
        employee.setGender(dto.getGender());
        employee.setBsalary(dto.getBsalary());
        return toDto(repository.save(employee));
    }

    @Override
    public void deleteEmployee(Integer empNo) {
        repository.delete(findEmployee(empNo));
    }

    @Override
    public List<EmployeeDTO> findByPrefix(String letter) {
        if (letter == null || letter.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Letter must not be blank");
        }
        return repository.findByEmpNameStartingWithIgnoreCase(letter.trim())
                .stream().map(this::toDto).toList();
    }

    @Override
    public List<EmployeeDTO> findByExperience(int years) {
        if (years < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Years must be zero or greater");
        }
        LocalDate cutoffDate = LocalDate.now().minusYears(years);
        return repository.findByDojBefore(cutoffDate).stream().map(this::toDto).toList();
    }

    @Override
    public List<EmployeeDTO> findByMinimumSalary(BigDecimal minSalary) {
        if (minSalary == null || minSalary.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum salary must be greater than zero");
        }
        return repository.findByBsalaryGreaterThanEqual(minSalary).stream().map(this::toDto).toList();
    }

    private Employee findEmployee(Integer empNo) {
        return repository.findById(empNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + empNo));
    }

    private Employee toEntity(EmployeeDTO dto) {
        Employee employee = new Employee();
        employee.setEmpName(dto.getEmpName());
        employee.setDoj(dto.getDoj());
        employee.setGender(dto.getGender());
        employee.setBsalary(dto.getBsalary());
        return employee;
    }

    private EmployeeDTO toDto(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmpNo(employee.getEmpNo());
        dto.setEmpName(employee.getEmpName());
        dto.setDoj(employee.getDoj());
        dto.setGender(employee.getGender());
        dto.setBsalary(employee.getBsalary());
        return dto;
    }
}
