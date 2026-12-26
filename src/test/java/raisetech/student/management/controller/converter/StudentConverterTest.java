
package raisetech.student.management.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;

class StudentConverterTest {

  private StudentConverter sut;

  @BeforeEach
  void before() {
    sut = new StudentConverter();
  }

  @Test
  void 受講生詳細の変換_正常に変換できること() {
    // 準備
    Student student = new Student();
    student.setId(1);
    student.setName("山田太郎");

    StudentCourse course = new StudentCourse();
    course.setStudentId(1);
    course.setCourseName("Javaコース");

    // 実行
    List<StudentDetail> actual = sut.convertStudentDetails(
        List.of(student), List.of(course), List.of()
    );

    // 検証
    assertEquals(1, actual.size());
    assertSame(student, actual.get(0).getStudent());

    assertEquals(1, actual.get(0).getStudentCourse().size());
    assertSame(course, actual.get(0).getStudentCourse().get(0));
  }

  @Test
  void 受講生詳細の変換_複数コースを紐付けられること() {
    // 準備
    Student student = new Student();
    student.setId(1);
    student.setName("山田太郎");

    StudentCourse course1 = new StudentCourse();
    course1.setStudentId(1);
    course1.setCourseName("Javaコース");

    StudentCourse course2 = new StudentCourse();
    course2.setStudentId(1);
    course2.setCourseName("AWSコース");

    // 実行
    List<StudentDetail> actual = sut.convertStudentDetails(
        List.of(student), List.of(course1, course2), List.of()
    );

    // 検証
    assertEquals(1, actual.size());
    assertEquals(2, actual.get(0).getStudentCourse().size());

    assertSame(course1, actual.get(0).getStudentCourse().get(0));
    assertSame(course2, actual.get(0).getStudentCourse().get(1));
  }

  @Test
  void 受講生詳細の変換_受講生ごとにコースを紐付けられること() {
    // 準備
    Student student1 = new Student();
    student1.setId(1);
    student1.setName("山田太郎");

    Student student2 = new Student();
    student2.setId(2);
    student2.setName("佐藤花子");

    StudentCourse course1 = new StudentCourse();
    course1.setStudentId(1);
    course1.setCourseName("Javaコース");

    StudentCourse course2 = new StudentCourse();
    course2.setStudentId(2);
    course2.setCourseName("AWSコース");

    StudentCourse course3 = new StudentCourse();
    course3.setStudentId(1);
    course3.setCourseName("SQLコース");

    // 実行
    List<StudentDetail> actual = sut.convertStudentDetails(
        List.of(student1, student2),
        List.of(course1, course2, course3),
        List.of()
    );

    // 検証
    assertEquals(2, actual.size());

    assertSame(student1, actual.get(0).getStudent());
    assertEquals(2, actual.get(0).getStudentCourse().size());
    assertSame(course1, actual.get(0).getStudentCourse().get(0));
    assertSame(course3, actual.get(0).getStudentCourse().get(1));

    assertSame(student2, actual.get(1).getStudent());
    assertEquals(1, actual.get(1).getStudentCourse().size());
    assertSame(course2, actual.get(1).getStudentCourse().get(0));
  }

  @Test
  void 受講生詳細の変換_コースがない場合は空リストになること() {
    // 準備
    Student student = new Student();
    student.setId(1);
    student.setName("山田太郎");

    // 実行
    List<StudentDetail> actual = sut.convertStudentDetails(
        List.of(student), List.of(), List.of()
    );

    // 検証
    assertEquals(1, actual.size());
    assertSame(student, actual.get(0).getStudent());
    assertEquals(0, actual.get(0).getStudentCourse().size());
  }

  @Test
  void 受講生詳細の変換_受講生が空の場合は空リストになること() {
    // 準備
    StudentCourse course = new StudentCourse();
    course.setStudentId(1);
    course.setCourseName("Javaコース");

    // 実行
    List<StudentDetail> actual = sut.convertStudentDetails(
        List.of(), List.of(course), List.of()
    );

    // 検証
    assertEquals(0, actual.size());
  }
}
