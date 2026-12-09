package raisetech.student.management.data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Student {
  private Integer id;

  @NotBlank(message = "氏名を入力してください")
  private String name;

  @NotBlank(message = "フリガナを入力してください")
  private String furigana;

  private String nickname;

  @NotBlank(message = "メールアドレスを入力してください")
  @Email(message = "正しいメールアドレス形式で入力してください")
  private String email;

  private String city;

  @NotNull(message = "年齢を入力してください")
  @Min(value = 0, message = "年齢は0歳以上で入力してください")
  @Max(value = 120, message = "年齢は120歳以下で入力してください")
  private Integer age;

  private String gender;

  @Size(max = 1000, message = "備考は1000文字以内で入力してください")
  private String remark;

  private boolean isDeleted;
}