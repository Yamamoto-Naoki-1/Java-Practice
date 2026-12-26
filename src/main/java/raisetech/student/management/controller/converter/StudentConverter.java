package raisetech.student.management.controller.converter;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import raisetech.student.management.data.ApplicationStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;

@Component
public class StudentConverter {

  public List<StudentDetail> convertStudentDetails(
      List<Student> students,
      List<StudentCourse> studentsCourse,
      List<ApplicationStatus> applicationStatuses
  ) {
    Map<Integer, List<StudentCourse>> courseMap = studentsCourse.stream()
        .collect(Collectors.groupingBy(StudentCourse::getStudentId));

    Map<Integer, ApplicationStatus> statusMap = applicationStatuses.stream()
        .collect(Collectors.toMap(
            ApplicationStatus::getStudentCourseId,
            status -> status
        ));

    return students.stream()
        .map(student -> {
          StudentDetail studentDetail = new StudentDetail();
          studentDetail.setStudent(student);

          List<StudentCourse> courses =
              courseMap.getOrDefault(student.getId(), List.of());

          courses.forEach(course ->
              course.setApplicationStatus(statusMap.get(course.getId()))
          );

          studentDetail.setStudentCourse(courses);
          return studentDetail;
        })
        .collect(Collectors.toList());
  }
}
