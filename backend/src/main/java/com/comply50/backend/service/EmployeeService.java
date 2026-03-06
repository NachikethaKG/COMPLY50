package com.comply50.backend.service;

import com.comply50.backend.model.Employee;
import com.comply50.backend.repository.EmployeeRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public Employee saveAndCalculate(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee must not be null");
        }

        Employee calculated = applyCompliance(employee);
        String employeeId = calculated.getEmployeeId();
        if (employeeId != null && !employeeId.trim().isEmpty()) {
            employeeRepository.findByEmployeeId(employeeId)
                .ifPresent(existing -> calculated.setId(existing.getId()));
        }
        return employeeRepository.save(calculated);
    }

    public List<Employee> saveAndCalculateAll(List<Employee> employees) {
        if (employees == null) {
            throw new IllegalArgumentException("Employees must not be null");
        }

        employees.forEach(emp -> {
            Employee calculated = applyCompliance(emp);
            String employeeId = calculated.getEmployeeId();
            if (employeeId != null && !employeeId.trim().isEmpty()) {
                employeeRepository.findByEmployeeId(employeeId)
                    .ifPresent(existing -> calculated.setId(existing.getId()));
            }
        });
        return employeeRepository.saveAll(employees);
    }

    private Employee applyCompliance(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee must not be null");
        }

        Double currentBasic = employee.getCurrentBasic();
        Double totalCTC = employee.getTotalCTC();
        Double hra = employee.getHra();
        Double fixedBonus = employee.getFixedBonus();

        final double pfRate = 0.12;
        final double gratuityRate = 0.0481;

        boolean restructured = false;
        Double revisedBasic = currentBasic;

        if (currentBasic == null || totalCTC == null || hra == null) {
            employee.setIsCompliant(false);
            employee.setComplianceStatus("Insufficient data");
            return employee;
        }

        double fixedBonusValue = fixedBonus == null ? 0.0 : fixedBonus;
        double currentEmployerPF = currentBasic * pfRate;
        double currentEmployeePF = currentBasic * pfRate;
        double currentGratuity = currentBasic * gratuityRate;
        double currentSpecialAllowance = totalCTC
            - (currentBasic + hra + fixedBonusValue + currentEmployerPF + currentGratuity);

        employee.setCurrentEmployerPF(currentEmployerPF);
        employee.setCurrentEmployeePF(currentEmployeePF);
        employee.setCurrentGratuity(currentGratuity);
        employee.setCurrentSpecialAllowance(currentSpecialAllowance);

        double currentTakeHome = (currentBasic + hra + currentSpecialAllowance + fixedBonusValue)
            - (currentBasic * pfRate);
        employee.setCurrentTakeHome(currentTakeHome);

        double minimumBasic = totalCTC * 0.5;
        if (currentBasic < minimumBasic) {
            restructured = true;
        }

        revisedBasic = totalCTC * 0.5;

        double revisedEmployerPF = revisedBasic * pfRate;
        double revisedEmployeePF = revisedBasic * pfRate;
        double revisedGratuity = revisedBasic * gratuityRate;
        double revisedSpecialAllowance = totalCTC
                - (revisedBasic + hra + fixedBonusValue + revisedEmployerPF + revisedGratuity);

        employee.setRevisedBasic(revisedBasic);
        employee.setEmployerPF(revisedEmployerPF);
        employee.setEmployeePF(revisedEmployeePF);
        employee.setGratuity(revisedGratuity);
        employee.setRevisedSpecialAllowance(revisedSpecialAllowance);

        double netTakeHome = (revisedBasic + hra + revisedSpecialAllowance + fixedBonusValue)
            - (revisedBasic * pfRate);
        employee.setNetTakeHome(netTakeHome);

        double pfImpact = revisedEmployeePF - currentEmployeePF;
        employee.setPfImpact(pfImpact);

        if (revisedSpecialAllowance < 0) {
            employee.setIsCompliant(false);
            employee.setComplianceStatus("CTC structure invalid");
        } else {
            employee.setIsCompliant(!restructured);
            employee.setComplianceStatus(restructured ? "Adjusted to 50% rule" : "Compliant");
        }

        return employee;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public void deleteByEmployeeId(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID must not be empty");
        }
        employeeRepository.deleteByEmployeeId(employeeId);
    }

    public void deleteById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Employee ID must not be null");
        }
        employeeRepository.deleteById(id);
    }

    public Employee updateByEmployeeId(String employeeId, Employee updatedEmployee) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID must not be empty");
        }
        if (updatedEmployee == null) {
            throw new IllegalArgumentException("Employee must not be null");
        }

        Optional<Employee> existing = employeeRepository.findByEmployeeId(employeeId);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Employee not found for ID: " + employeeId);
        }

        updatedEmployee.setId(existing.get().getId());
        updatedEmployee.setEmployeeId(employeeId);
        Employee calculated = applyCompliance(updatedEmployee);
        return employeeRepository.save(calculated);
    }
}
