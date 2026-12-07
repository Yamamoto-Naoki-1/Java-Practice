package raisetech.student.management.controller.converter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;

@Component
public class StudentConverter {

  public List<StudentDetail> convertStudentDetails(
      List<Student> students,
      List<StudentCourse> studentsCourse
  ) {
    Map<Integer, List<StudentCourse>> courseMap = studentsCourse.stream()
        .collect(Collectors.groupingBy(StudentCourse::getStudentId));

    return students.stream()
        .map(student -> {
          StudentDetail studentDetail = new StudentDetail();
          studentDetail.setStudent(student);
          studentDetail.setStudentCourse(
              courseMap.getOrDefault(student.getId(), List.of())
          );
          return studentDetail;
        })
        .collect(Collectors.toList());
  }
}
