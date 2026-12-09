package raisetech.student.management.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import raisetech.student.management.data.Student;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.exception.TestException;
import raisetech.student.management.service.StudentService;

@RestController
@RequestMapping("/api")
public class StudentApiController {

  private final StudentService service;

  public StudentApiController(StudentService service) {
    this.service = service;
  }

  @GetMapping("/studentDetails")
  public List<StudentDetail> getStudentDetails() {
    return service.searchStudentListWithCourse();
  }

  // IDで受講生を検索
  @GetMapping("/student/{id}")
  public Student getStudentById(@PathVariable Integer id) throws TestException {
    return service.findStudentById(id);
  }

  @PostMapping("/student")
  public String registerStudent(@Valid @RequestBody StudentDetail studentDetail) {
    service.registerNewStudent(studentDetail);
    return "受講生を登録しました：" + studentDetail.getStudent().getName();
  }
}
