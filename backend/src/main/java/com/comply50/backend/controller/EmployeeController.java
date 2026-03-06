package com.comply50.backend.controller;

import com.comply50.backend.model.Employee;
import com.comply50.backend.service.EmployeeService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping("/calculate")
    public Employee calculate(@RequestBody Employee employee) {
        return employeeService.saveAndCalculate(employee);
    }

    @PostMapping("/bulk-calculate")
    public List<Employee> bulkCalculate(@RequestBody List<Employee> employees) {
        return employees.stream()
                .map(employeeService::saveAndCalculate)
                .collect(Collectors.toList());
    }

    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @DeleteMapping("/{employeeId}")
    public void deleteByEmployeeId(@PathVariable String employeeId) {
        employeeService.deleteByEmployeeId(employeeId);
    }

    @DeleteMapping("/id/{id}")
    public void deleteById(@PathVariable Long id) {
        employeeService.deleteById(id);
    }

    @PutMapping("/{employeeId}")
    public Employee updateByEmployeeId(
            @PathVariable String employeeId,
            @RequestBody Employee employee) {
        return employeeService.updateByEmployeeId(employeeId, employee);
    }
}
