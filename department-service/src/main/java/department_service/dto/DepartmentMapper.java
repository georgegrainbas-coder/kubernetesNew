package department_service.dto;

import department_service.model.Department;

import java.util.List;

public final class DepartmentMapper{
    private DepartmentMapper(){}
    public static DepartmentDto toDto(Department department) {
        return new DepartmentDto(department.getId(), department.getName());
    }
    public static DepartmentWithEmployeesDto toDtoWithEmployees(Department department, List<EmployeeDto> employees){
        return new DepartmentWithEmployeesDto(department.getId(), department.getName(), employees);
    }

    public static Department toEntity(DepartmentDto dto){
        Department department = new Department();
        department.setId(dto.id());
        department.setName(dto.name());
        return department;
    }


}
