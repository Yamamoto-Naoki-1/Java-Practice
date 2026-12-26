package raisetech.student.management.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;

import raisetech.student.management.controller.converter.StudentConverter;
import raisetech.student.management.data.ApplicationStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.repository.ApplicationStatusRepository;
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

  @Mock
  private ApplicationStatusRepository applicationStatusRepository;

  private StudentService sut;

  @BeforeEach
  void before() {
    sut = new StudentService(
        studentRepository,
        studentCourseRepository,
        converter,
        applicationStatusRepository
    );
  }

  @Test
  void 受講生詳細の一覧検索_正常に検索できること() {

    // テストデータを準備
    List<Student> students = new ArrayList<>();
    List<StudentCourse> studentsCourse = new ArrayList<>();
    List<ApplicationStatus> applicationStatuses = new ArrayList<>();
    List<StudentDetail> expected = new ArrayList<>();

    // Mockの戻り値を設定
    when(studentRepository.findAllStudents()).thenReturn(students);
    when(studentCourseRepository.findAll()).thenReturn(studentsCourse);
    when(applicationStatusRepository.findAll()).thenReturn(applicationStatuses);
    when(converter.convertStudentDetails(
        students, studentsCourse, applicationStatuses))
        .thenReturn(expected);

    // テスト対象のメソッドを実行
    List<StudentDetail> actual = sut.searchStudentListWithCourse();

    // 実行結果を検証
    assertSame(expected, actual);

    // 各メソッドが1回ずつ呼ばれたことを検証
    verify(studentRepository, times(1)).findAllStudents();
    verify(studentCourseRepository, times(1)).findAll();
    verify(applicationStatusRepository, times(1)).findAll();
    verify(converter, times(1)).convertStudentDetails(
        students, studentsCourse, applicationStatuses);
  }

  @Test
  void 受講生情報とコース情報の登録_正常に登録できること() {

    // テストデータを準備
    Student student = new Student();
    student.setName("テスト太郎");
    student.setEmail("test@example.com");

    StudentCourse studentCourse = new StudentCourse();
    studentCourse.setCourseName("Javaコース");
    studentCourse.setStartDate(LocalDate.of(2026, 12, 19));
    studentCourse.setExpectedEndDate(LocalDate.of(2027, 6, 19));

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

    // Repositoryの更新件数を設定
    when(studentRepository.updateStudentInfo(student)).thenReturn(1);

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

  @Test
  void コース情報の更新_Repositoryに更新対象が渡されること() {
    StudentCourse course = new StudentCourse();
    course.setId(1);
    course.setStudentId(1);
    course.setCourseName("Javaコース");
    course.setStartDate(LocalDate.of(2026, 12, 19));
    course.setExpectedEndDate(LocalDate.of(2027, 6, 19));

    when(studentCourseRepository.updateStudentCourse(course))
        .thenReturn(1);

    sut.updateStudentCourse(course);

    verify(studentCourseRepository, times(1))
        .updateStudentCourse(course);
  }

  @Test
  void コース情報の削除_申込状況を先に削除してからコースを削除すること() {
    when(studentCourseRepository.deleteStudentCourse(1))
        .thenReturn(1);

    sut.deleteStudentCourse(1);

    InOrder inOrder = inOrder(
        applicationStatusRepository,
        studentCourseRepository
    );

    inOrder.verify(applicationStatusRepository)
        .deleteApplicationStatusByStudentCourseId(1);

    inOrder.verify(studentCourseRepository)
        .deleteStudentCourse(1);
  }

  @Test
  void コース情報の一括更新_すべてのコース情報が更新されること() {
    StudentCourse course1 = new StudentCourse();
    course1.setId(1);
    course1.setStartDate(LocalDate.of(2026, 12, 19));
    course1.setExpectedEndDate(LocalDate.of(2027, 6, 19));

    StudentCourse course2 = new StudentCourse();
    course2.setId(2);
    course2.setStartDate(LocalDate.of(2026, 12, 19));
    course2.setExpectedEndDate(LocalDate.of(2027, 6, 19));

    List<StudentCourse> courses = List.of(course1, course2);

    when(studentCourseRepository.updateStudentCourse(course1))
        .thenReturn(1);
    when(studentCourseRepository.updateStudentCourse(course2))
        .thenReturn(1);

    sut.updateStudentCourses(courses);

    verify(studentCourseRepository).updateStudentCourse(course1);
    verify(studentCourseRepository).updateStudentCourse(course2);
  }

  @Test
  void コース情報の更新_存在しないIDの場合は例外を返すこと() {
    StudentCourse course = new StudentCourse();
    course.setId(999);
    course.setStartDate(LocalDate.of(2026, 12, 19));
    course.setExpectedEndDate(LocalDate.of(2027, 6, 19));

    when(studentCourseRepository.updateStudentCourse(course))
        .thenReturn(0);

    assertThrows(
        IllegalArgumentException.class,
        () -> sut.updateStudentCourse(course)
    );
  }

  @Test
  void 申込状況の更新_正常な状態に更新できること() {
    ApplicationStatus applicationStatus = new ApplicationStatus();
    applicationStatus.setStudentCourseId(13);
    applicationStatus.setStatus("本申込");

    ApplicationStatus existingStatus = new ApplicationStatus();
    existingStatus.setStudentCourseId(13);
    existingStatus.setStatus("仮申込");

    when(applicationStatusRepository.findByStudentCourseId(13))
        .thenReturn(existingStatus);
    when(applicationStatusRepository.updateApplicationStatus(applicationStatus))
        .thenReturn(1);

    sut.updateApplicationStatus(applicationStatus);

    verify(applicationStatusRepository)
        .updateApplicationStatus(applicationStatus);
  }

  @Test
  void 申込状況の更新_不正な状態の場合は例外を返すこと() {
    ApplicationStatus applicationStatus = new ApplicationStatus();
    applicationStatus.setStudentCourseId(13);
    applicationStatus.setStatus("未確定");

    ApplicationStatus existingStatus = new ApplicationStatus();
    existingStatus.setStudentCourseId(13);

    when(applicationStatusRepository.findByStudentCourseId(13))
        .thenReturn(existingStatus);

    assertThrows(
        IllegalArgumentException.class,
        () -> sut.updateApplicationStatus(applicationStatus)
    );

    verify(applicationStatusRepository, never())
        .updateApplicationStatus(any());
  }

  @Test
  void 申込状況の更新_存在しないコースの場合は例外を返すこと() {
    ApplicationStatus applicationStatus = new ApplicationStatus();
    applicationStatus.setStudentCourseId(9999);
    applicationStatus.setStatus("受講中");

    when(applicationStatusRepository.findByStudentCourseId(9999))
        .thenReturn(null);

    assertThrows(
        IllegalArgumentException.class,
        () -> sut.updateApplicationStatus(applicationStatus)
    );

    verify(applicationStatusRepository, never())
        .updateApplicationStatus(any());
  }

  @Test
  void 受講生情報の論理削除_正常に削除できること() {
    when(studentRepository.deleteStudentInfo(1)).thenReturn(1);

    sut.deleteStudentInfo(1);

    verify(studentRepository, times(1)).deleteStudentInfo(1);
  }

  @Test
  void 受講生情報の論理削除_存在しないIDの場合は例外を返すこと() {
    when(studentRepository.deleteStudentInfo(999)).thenReturn(0);

    assertThrows(
        IllegalArgumentException.class,
        () -> sut.deleteStudentInfo(999)
    );
  }

  @Test
  void 既存受講生へのコース追加_正常に登録できること() throws Exception {
    Student student = new Student();
    student.setId(2);

    StudentCourse course = new StudentCourse();
    course.setStudentId(2);
    course.setCourseName("AWSコース");
    course.setStartDate(LocalDate.of(2027, 1, 1));
    course.setExpectedEndDate(LocalDate.of(2027, 6, 1));

    when(studentRepository.findStudentById(2)).thenReturn(student);

    doAnswer(invocation -> {
      StudentCourse registered = invocation.getArgument(0);
      registered.setId(100);
      return null;
    }).when(studentCourseRepository).registerStudentCourse(course);

    sut.registerStudentCourse(course);

    verify(studentCourseRepository).registerStudentCourse(course);
    verify(applicationStatusRepository).registerApplicationStatus(
        argThat(status ->
            status.getStudentCourseId().equals(100)
                && status.getStatus().equals("仮申込")
        )
    );
  }

  @Test
  void 既存受講生へのコース追加_存在しない受講生の場合は登録されないこと() {
    StudentCourse course = new StudentCourse();
    course.setStudentId(999);
    course.setCourseName("AWSコース");
    course.setStartDate(LocalDate.of(2027, 1, 1));
    course.setExpectedEndDate(LocalDate.of(2027, 6, 1));

    when(studentRepository.findStudentById(999)).thenReturn(null);

    assertThrows(
        raisetech.student.management.exception.TestException.class,
        () -> sut.registerStudentCourse(course)
    );

    verify(studentCourseRepository, never()).registerStudentCourse(any());
    verify(applicationStatusRepository, never()).registerApplicationStatus(any());
  }

  @Test
  void 既存受講生へのコース追加_受講生ID未入力の場合は登録されないこと() {
    StudentCourse course = new StudentCourse();
    course.setCourseName("AWSコース");
    course.setStartDate(LocalDate.of(2027, 1, 1));
    course.setExpectedEndDate(LocalDate.of(2027, 6, 1));

    assertThrows(
        IllegalArgumentException.class,
        () -> sut.registerStudentCourse(course)
    );

    verifyNoInteractions(studentRepository, studentCourseRepository,
        applicationStatusRepository);
  }

  @Test
  void 既存受講生へのコース追加_終了予定日が開始日より前なら登録されないこと()
      throws Exception {
    Student student = new Student();
    student.setId(2);

    StudentCourse course = new StudentCourse();
    course.setStudentId(2);
    course.setCourseName("AWSコース");
    course.setStartDate(LocalDate.of(2027, 6, 1));
    course.setExpectedEndDate(LocalDate.of(2027, 1, 1));

    when(studentRepository.findStudentById(2)).thenReturn(student);

    assertThrows(
        IllegalArgumentException.class,
        () -> sut.registerStudentCourse(course)
    );

    verify(studentCourseRepository, never()).registerStudentCourse(any());
    verify(applicationStatusRepository, never()).registerApplicationStatus(any());
  }
}
