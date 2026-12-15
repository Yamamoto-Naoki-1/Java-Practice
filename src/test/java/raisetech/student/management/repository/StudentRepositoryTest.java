package raisetech.student.management.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import raisetech.student.management.data.Student;

@MybatisTest
class StudentRepositoryTest {

  @Autowired
  private StudentRepository sut;

  @Test
  void 受講生の全件検索が行えること() {
    List<Student> actual = sut.findAll();

    assertEquals(3, actual.size());
  }

  @Test
  void 名前で受講生を検索できること() {
    Student actual = sut.searchByName("山田太郎");

    assertEquals("山田太郎", actual.getName());
  }

  @Test
  void 受講生の登録が行えること() {
    sut.registerStudent("江並公史", 36);

    Student actual = sut.searchByName("江並公史");

    assertEquals("江並公史", actual.getName());
    assertEquals(36, actual.getAge());
  }

  @Test
  void 受講生の情報を更新できること() {
    sut.updateStudent(1, "江並公史", 36);

    Student actual = sut.searchByName("江並公史");

    assertEquals("江並公史", actual.getName());
    assertEquals(36, actual.getAge());
  }

  @Test
  void 受講生の情報を削除できること() {
    sut.deleteStudent(1);

    Student actual = sut.searchByName("山田太郎");

    assertEquals(null, actual);
  }

  @Test
  void 三十代の受講生を検索できること() {
    List<Student> actual = sut.searchStudentInTheirThirties();

    assertEquals(2, actual.size());
  }

  @Test
  void 削除されていない受講生を全件取得できること() {
    List<Student> actual = sut.findAllStudents();

    assertEquals(4, actual.size());
  }

  @Test
  void 新しい受講生を登録できること() {
    Student student = new Student();
    student.setName("江並公史");
    student.setFurigana("エナミコウシ");
    student.setNickname("コウシ");
    student.setEmail("enami@example.com");
    student.setCity("東京");
    student.setAge(36);
    student.setGender("男性");
    student.setRemark("");

    sut.registerNewStudent(student);

    Student actual = sut.findStudentById(student.getId());

    assertEquals("江並公史", actual.getName());
    assertEquals(36, actual.getAge());
  }

  @Test
  void IDを指定して受講生を検索できること() {
    Student actual = sut.findStudentById(1);

    assertEquals("山田太郎", actual.getName());
    assertEquals(25, actual.getAge());
  }

  @Test
  void 受講生管理テーブルの情報を更新できること() {
    Student student = sut.findStudentById(1);

    student.setName("江並公史");
    student.setAge(36);

    sut.updateStudentInfo(student);

    Student actual = sut.findStudentById(1);

    assertEquals("江並公史", actual.getName());
    assertEquals(36, actual.getAge());
  }
}
