package raisetech.student.management.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import raisetech.student.management.controller.converter.StudentConverter;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.repository.StudentCourseRepository;
import raisetech.student.management.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

  @Mock
  private StudentRepository studentRepository;

  @Mock
  private StudentCourseRepository studentCourseRepository;

  @Mock
  private StudentConverter converter;

  private StudentService sut;

  @BeforeEach
  void before() {
    sut = new StudentService(
        studentRepository,
        studentCourseRepository,
        converter
    );
  }

  @Test
  void 受講生詳細の一覧検索_正常に検索できること() {

    // テストデータを準備
    List<Student> students = new ArrayList<>();
    List<StudentCourse> studentsCourse = new ArrayList<>();
    List<StudentDetail> expected = new ArrayList<>();

    // Mockの戻り値を設定
    when(studentRepository.findAllStudents()).thenReturn(students);
    when(studentCourseRepository.findAll()).thenReturn(studentsCourse);
    when(converter.convertStudentDetails(students, studentsCourse))
        .thenReturn(expected);

    // テスト対象のメソッドを実行
    List<StudentDetail> actual = sut.searchStudentListWithCourse();

    // 実行結果を検証
    assertSame(expected, actual);

    // 各メソッドが1回ずつ呼ばれたことを検証
    verify(studentRepository, times(1)).findAllStudents();
    verify(studentCourseRepository, times(1)).findAll();
    verify(converter, times(1)).convertStudentDetails(students, studentsCourse);
  }

  @Test
  void 受講生情報とコース情報の登録_正常に登録できること() {

    // テストデータを準備
    Student student = new Student();
    student.setName("テスト太郎");
    student.setEmail("test@example.com");

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseName("Javaコース");

    StudentDetail studentDetail = new StudentDetail();
    studentDetail.setStudent(student);
    studentDetail.setStudentCourseInput(studentCourse);

    // 受講生登録時に、DBが自動採番したIDを設定する動きを再現
    doAnswer(invocation -> {
      Student registeredStudent = invocation.getArgument(0);
      registeredStudent.setId(123);
      return null;
    }).when(studentRepository).registerNewStudent(student);

    // テスト対象のメソッドを実行
    sut.registerNewStudent(studentDetail);

    // コース情報に受講生IDが設定されたことを検証
    assertEquals(123, studentCourse.getStudentId());

    // 各Repositoryが呼び出されたことを検証
    verify(studentRepository, times(1)).registerNewStudent(student);
    verify(studentCourseRepository, times(1)).registerStudentCourse(studentCourse);
  }

  @Test
  void 受講生情報の更新_Repositoryに更新対象が渡されること() {

    // テストデータを準備
    Student student = new Student();
    student.setId(123);
    student.setName("更新後のテスト太郎");
    student.setEmail("updated@example.com");

    // テスト対象のメソッドを実行
    sut.updateStudentInfo(student);

    // Repositoryに更新対象のStudentが渡されたことを検証
    verify(studentRepository, times(1)).updateStudentInfo(student);
  }

  @Test
  void 受講生の名前検索_検索結果を返すこと() {

    // テストデータを準備
    Student expected = new Student();
    expected.setId(123);
    expected.setName("テスト太郎");

    // Mockの戻り値を設定
    when(studentRepository.searchByName("テスト太郎"))
        .thenReturn(expected);

    // テスト対象のメソッドを実行
    Student actual = sut.searchByName("テスト太郎");

    // 実行結果を検証
    assertSame(expected, actual);

    // Repositoryが1回呼び出されたことを検証
    verify(studentRepository, times(1)).searchByName("テスト太郎");
  }

  @Test
  void 受講生の登録_Repositoryに名前と年齢が渡されること() {

    // テスト対象のメソッドを実行
    sut.registerStudent("テスト太郎", 25);

    // Repositoryが正しい引数で1回呼び出されたことを検証
    verify(studentRepository, times(1))
        .registerStudent("テスト太郎", 25);
  }

  @Test
  void 受講生の更新_RepositoryにIDと名前と年齢が渡されること() {

    // テスト対象のメソッドを実行
    sut.updateStudent(123, "更新後のテスト太郎", 26);

    // Repositoryが正しい引数で1回呼び出されたことを検証
    verify(studentRepository, times(1))
        .updateStudent(123, "更新後のテスト太郎", 26);
  }
}
