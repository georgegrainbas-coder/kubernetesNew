package employee_service.dto;

public record EmployeeDto(
        Long id,
        Long departmentId,
        String name,
        int age,
        String position
) {
}
