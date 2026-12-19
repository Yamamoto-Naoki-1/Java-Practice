
package raisetech.student.management.data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

  @NotNull(message = "開始日を入力してください")
  private LocalDate startDate;

  @NotNull(message = "終了予定日を入力してください")
  private LocalDate expectedEndDate;

  private ApplicationStatus applicationStatus;
}
