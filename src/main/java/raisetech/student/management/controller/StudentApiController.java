package raisetech.student.management.controller;

import java.util.List;
import org.springframework.web.bind.annotation.RestController;
import raisetech.student.management.data.Student;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.exception.TestException;
import raisetech.student.management.service.StudentService;

@RestController
public class StudentApiController implements StudentApiControllerInterface {

  private final StudentService service;

  public StudentApiController(StudentService service) {
    this.service = service;
  }

  @Override
  public List<StudentDetail> getStudentDetails() {
    return service.searchStudentListWithCourse();
  }

  @Override
  public Student getStudentById(Integer id) throws TestException {
    return service.findStudentById(id);
  }

  @Override
  public String registerStudent(StudentDetail studentDetail) {
    service.registerNewStudent(studentDetail);
    return "受講生を登録しました：" + studentDetail.getStudent().getName();
  }
}
