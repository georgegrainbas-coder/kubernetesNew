package department_service.client;


import department_service.dto.EmployeeDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange
public interface EmployeeClient{
    @GetExchange("/employee/department/{departmentId}")
    public List<EmployeeDto> findByDepartmentId(@PathVariable("departmentId") Long departmentId);
}