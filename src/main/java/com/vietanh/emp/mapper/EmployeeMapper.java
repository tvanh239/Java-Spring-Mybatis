package com.vietanh.emp.mapper;

import com.vietanh.emp.dto.EmployeeDto;
import com.vietanh.emp.entity.Employee;

public class EmployeeMapper {
    public static EmployeeDto maptoEmployeeDto(Employee e) {
        return new EmployeeDto(
            e.getId(),
            e.getFirstName(),
            e.getLastName(),
            e.getEmail()
        );
    }

    public static Employee maptoEmployee(EmployeeDto employeeDto) {
        return new Employee(
            employeeDto.getId(),
            employeeDto.getFirstName(),
            employeeDto.getLastName(),
            employeeDto.getEmail()
        );
    }
}
