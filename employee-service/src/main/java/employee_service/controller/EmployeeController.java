package employee_service.controller;


import employee_service.dto.EmployeeDto;
import employee_service.dto.EmployeeMapper;
import employee_service.exception.EmployeeNotFoundException;
import employee_service.model.Employee;
import employee_service.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/employee")
public class EmployeeController {


    private final EmployeeRepository repository;

    @PostMapping
    public ResponseEntity<EmployeeDto> add(@RequestBody EmployeeDto employeeDto) {
        log.info("Employee add: {}", employeeDto);
        Employee saved = repository.save(EmployeeMapper.toEntity(employeeDto));
        return ResponseEntity.status(HttpStatus.CREATED).body(EmployeeMapper.toDto(saved));
    }

    @GetMapping
    public ResponseEntity<List<EmployeeDto>> findAll() {
        log.info("Employee findAll");
        List<EmployeeDto> employees = repository.findAll().stream()
                .map(EmployeeMapper::toDto)
                .toList();
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> findById(@PathVariable("id") Long id) {
        log.info("Employee find: id={}", id);
        Employee employee = repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        return ResponseEntity.ok(EmployeeMapper.toDto(employee));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<EmployeeDto>> findByDepartmentId(@PathVariable("departmentId") Long departmentId) {
        log.info("Employee find: departmentId={}", departmentId);
        List<EmployeeDto> employees = repository.findByDepartmentId(departmentId).stream()
                .map(EmployeeMapper::toDto)
                .toList();
        return ResponseEntity.ok(employees);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDto> update(@PathVariable("id") Long id,
                                              @RequestBody EmployeeDto employeeDto) {
        log.info("Employee update: id={}, payload={}", id, employeeDto);
        Employee existing = repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        existing.setName(employeeDto.name());
        existing.setAge(employeeDto.age());
        existing.setPosition(employeeDto.position());
        existing.setDepartmentId(employeeDto.departmentId());

        return ResponseEntity.ok(EmployeeMapper.toDto(repository.save(existing)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        log.info("Employee delete: id={}", id);
        if (!repository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}