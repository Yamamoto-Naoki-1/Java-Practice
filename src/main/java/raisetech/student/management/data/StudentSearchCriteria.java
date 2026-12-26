package raisetech.student.management.data;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentSearchCriteria {

  // 氏名（部分一致）
  private String name;

  // 市区町村（部分一致）
  private String city;

  // 年齢の下限
  private Integer minAge;

  // 年齢の上限
  private Integer maxAge;
}
