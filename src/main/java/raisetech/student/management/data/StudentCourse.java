package raisetech.student.management.data;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentCourse {
  private Integer id;
  private Integer studentId;

  @NotBlank(message = "コース名を入力してください")
  private String courseName;

  private LocalDate startDate;
  private LocalDate expectedEndDate;
}
