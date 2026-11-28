package employee_service.dto;

import employee_service.model.Employee;

public class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static EmployeeDto toDto(Employee employee) {
        return new EmployeeDto(
                employee.getId(),
                employee.getDepartmentId(),
                employee.getName(),
                employee.getAge(),
                employee.getPosition()
        );
    }

    public static Employee toEntity(EmployeeDto dto) {
        Employee employee = new Employee();
        employee.setId(dto.id());
        employee.setDepartmentId(dto.departmentId());
        employee.setName(dto.name());
        employee.setAge(dto.age());
        employee.setPosition(dto.position());
        return employee;
    }
}