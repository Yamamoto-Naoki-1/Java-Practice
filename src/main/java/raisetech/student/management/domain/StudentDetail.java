package raisetech.student.management.domain;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;

@Getter
@Setter
public class StudentDetail {

  @Valid
  @NotNull(message = "コース情報を入力してください")
  private StudentCourse studentCourseInput;

  @Valid
  @NotNull(message = "受講生情報を入力してください")
  private Student student;

  private List<StudentCourse> studentCourse;
}
