package department_service.controller;

import department_service.client.EmployeeClient;
import department_service.dto.DepartmentDto;
import department_service.dto.DepartmentMapper;
import department_service.dto.DepartmentWithEmployeesDto;
import department_service.dto.EmployeeDto;
import department_service.exception.DepartmentNotFoundException;
import department_service.model.Department;
import department_service.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/department")
public class DepartmentController {
    private final DepartmentRepository repository;
    private final CircuitBreakerFactory circuitBreakerFactory;
    private final EmployeeClient employeeClient;

    @PostMapping
    public ResponseEntity<DepartmentDto> add(@RequestBody DepartmentDto departmentDto){
        log.info("Department add: {}", departmentDto);
        Department saved = repository.save(DepartmentMapper.toEntity(departmentDto));
        return ResponseEntity.status(HttpStatus.CREATED).body(DepartmentMapper.toDto(saved));
    }

    @GetMapping
    public ResponseEntity<List<DepartmentDto>> findAll(){
        log.info("Department findAll");
        List<DepartmentDto> departments = repository.findAll().stream()
                .map(DepartmentMapper::toDto)
                .toList();
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDto> findById(@PathVariable Long id){
        log.info("Department findById: {}", id);
        Department department = repository.findById(id)
                .orElseThrow(()-> new DepartmentNotFoundException(id));
        return ResponseEntity.ok(DepartmentMapper.toDto(department));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepartmentDto> update(@PathVariable Long id, @RequestBody DepartmentDto departmentDto){
        log.info("Department update: {}, payload: {},", id);
        Department existing = repository.findById(id)
                .orElseThrow(()-> new DepartmentNotFoundException(id));
        existing.setName(departmentDto.name());
        return ResponseEntity.ok(DepartmentMapper.toDto(repository.save(existing)));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        log.info("Department delete: {}", id);
        if(!repository.existsById(id)){
            throw new DepartmentNotFoundException(id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/with-employees")
    public ResponseEntity<List<DepartmentWithEmployeesDto>> findAllWithEmployees(){
        log.info("Department findAllWithEmployees");
        List<DepartmentWithEmployeesDto> result = repository.findAll().stream()
                .map(department -> DepartmentMapper.toDtoWithEmployees(
                        department,
                        circuitBreakerFactory.create("employee-service").run(
                                ()-> employeeClient.findByDepartmentId(department.getId()),
                                throwable -> {
                                    log.warn("Employee Fallback, Employees Data's unavailable", department.getId(), throwable.getMessage());
                                    return List.<EmployeeDto>of();})))
                .toList();
        return ResponseEntity.ok(result);

    }}