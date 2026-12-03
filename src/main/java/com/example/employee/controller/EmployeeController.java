package com.example.employee.controller;

import com.example.employee.dto.EmployeeDTO;
import com.example.employee.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@CrossOrigin
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDTO addEmployee(@Valid @RequestBody EmployeeDTO dto) {
        return service.addEmployee(dto);
    }

    @GetMapping
    public List<EmployeeDTO> getAllEmployees() {
        return service.getAllEmployees();
    }

    @GetMapping("/{empNo}")
    public EmployeeDTO getEmployeeById(@PathVariable Integer empNo) {
        return service.getEmployeeById(empNo);
    }

    @PutMapping("/{empNo}")
    public EmployeeDTO updateEmployee(@PathVariable Integer empNo, @Valid @RequestBody EmployeeDTO dto) {
        return service.updateEmployee(empNo, dto);
    }

    @DeleteMapping("/{empNo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmployee(@PathVariable Integer empNo) {
        service.deleteEmployee(empNo);
    }

    @GetMapping("/reports/prefix")
    public List<EmployeeDTO> reportByPrefix(@RequestParam String letter) {
        return service.findByPrefix(letter);
    }

    @GetMapping("/reports/experience")
    public List<EmployeeDTO> reportByExperience(@RequestParam int years) {
        return service.findByExperience(years);
    }

    @GetMapping("/reports/salary")
    public List<EmployeeDTO> reportBySalary(@RequestParam BigDecimal minSalary) {
        return service.findByMinimumSalary(minSalary);
    }
}
