package raisetech.student.management.controller;

import java.util.List;
import org.springframework.web.bind.annotation.RestController;
import raisetech.student.management.data.ApplicationStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.data.StudentSearchCriteria;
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
  public List<StudentDetail> getStudentDetails(
      String name,
      String city,
      Integer minAge,
      Integer maxAge
  ) {
    StudentSearchCriteria criteria = new StudentSearchCriteria();

    criteria.setName(name);
    criteria.setCity(city);
    criteria.setMinAge(minAge);
    criteria.setMaxAge(maxAge);

    return service.searchStudentListWithCourse(criteria);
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

  @Override
  public void registerStudentCourse(StudentCourse studentCourse)
      throws TestException {
    service.registerStudentCourse(studentCourse);
  }

  @Override
  public void updateStudentCourse(Integer id, StudentCourse studentCourse) {
    studentCourse.setId(id);
    service.updateStudentCourse(studentCourse);
  }

  @Override
  public void deleteStudentCourse(Integer id) {
    service.deleteStudentCourse(id);
  }

  @Override
  public void updateStudentCourses(List<StudentCourse> studentCourses) {
    service.updateStudentCourses(studentCourses);
  }

  // 申込状況を更新
  @Override
  public void updateApplicationStatus(
      Integer studentCourseId,
      ApplicationStatus applicationStatus
  ) {
    applicationStatus.setStudentCourseId(studentCourseId);
    service.updateApplicationStatus(applicationStatus);
  }
}
