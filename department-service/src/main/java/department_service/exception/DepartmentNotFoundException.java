package department_service.exception;

public class DepartmentNotFoundException extends RuntimeException{
    public DepartmentNotFoundException(Long id){
        super("Departemtn Not Found:" + id);
    }
}
