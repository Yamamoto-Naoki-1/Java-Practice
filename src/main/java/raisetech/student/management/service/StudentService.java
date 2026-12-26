package raisetech.student.management.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import raisetech.student.management.controller.converter.StudentConverter;
import raisetech.student.management.data.ApplicationStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.data.StudentSearchCriteria;
import raisetech.student.management.repository.ApplicationStatusRepository;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.exception.TestException;
import raisetech.student.management.repository.StudentCourseRepository;
import raisetech.student.management.repository.StudentRepository;

@Service
public class StudentService {

  private final ApplicationStatusRepository applicationStatusRepository;
  private final StudentRepository studentRepository;
  private final StudentCourseRepository studentCourseRepository;
  private final StudentConverter converter;

  @Autowired
  public StudentService(
      StudentRepository studentRepository,
      StudentCourseRepository studentCourseRepository,
      StudentConverter converter,
      ApplicationStatusRepository applicationStatusRepository
  ) {
    this.studentRepository = studentRepository;
    this.studentCourseRepository = studentCourseRepository;
    this.converter = converter;
    this.applicationStatusRepository = applicationStatusRepository;
  }

  // 30代の受講生を検索
  public List<Student> searchStudentsInTheirThirties() {
    return studentRepository.searchStudentInTheirThirties();
  }

  // 受講生管理システム用：全受講生を検索
  public List<Student> searchAllStudentList() {
    return studentRepository.findAllStudents();
  }

  // Javaコースの受講情報を検索
  public List<StudentCourse> findJavaCourseEnrollments() {
    return studentCourseRepository.findJavaCourseEnrollments();
  }

  // 受講生とコース情報をまとめて検索
  public List<StudentDetail> searchStudentListWithCourse() {
    List<Student> students = studentRepository.findAllStudents();
    List<StudentCourse> studentsCourse = studentCourseRepository.findAll();
    List<ApplicationStatus> applicationStatuses =
        applicationStatusRepository.findAll();

    return converter.convertStudentDetails(
        students, studentsCourse, applicationStatuses);
  }

  // 検索条件を指定して受講生とコース情報を検索
  public List<StudentDetail> searchStudentListWithCourse(
      StudentSearchCriteria criteria
  ) {
    // 名前の前後の空白を除去
    if (criteria.getName() != null) {
      String name = criteria.getName().trim();
      criteria.setName(name.isEmpty() ? null : name);
    }

    // 市区町村の前後の空白を除去
    if (criteria.getCity() != null) {
      String city = criteria.getCity().trim();
      criteria.setCity(city.isEmpty() ? null : city);
    }

    // 年齢の範囲をチェック
    Integer minAge = criteria.getMinAge();
    Integer maxAge = criteria.getMaxAge();

    if (minAge != null && (minAge < 0 || minAge > 120)) {
      throw new IllegalArgumentException("最低年齢は0～120で指定してください。");
    }

    if (maxAge != null && (maxAge < 0 || maxAge > 120)) {
      throw new IllegalArgumentException("最高年齢は0～120で指定してください。");
    }

    if (minAge != null && maxAge != null && minAge > maxAge) {
      throw new IllegalArgumentException("最低年齢は最高年齢以下にしてください。");
    }

    // 検索条件に一致する受講生を取得
    List<Student> students = studentRepository.searchStudents(criteria);

    // コース情報を取得
    List<StudentCourse> studentsCourse = studentCourseRepository.findAll();

    // 申込状況を取得
    List<ApplicationStatus> applicationStatuses =
        applicationStatusRepository.findAll();

    // 受講生・コース・申込状況をまとめて返す
    return converter.convertStudentDetails(
        students, studentsCourse, applicationStatuses);
  }

  // 以前のCRUD課題：全受講生
  public List<Student> findAll() {
    return studentRepository.findAll();
  }

  // 以前のCRUD課題：名前で検索
  public Student searchByName(String name) {
    return studentRepository.searchByName(name);
  }

  // 以前のCRUD課題：登録
  public void registerStudent(String name, int age) {
    studentRepository.registerStudent(name, age);
  }

  // 以前のCRUD課題：更新
  public void updateStudent(int id, String name, int age) {
    studentRepository.updateStudent(id, name, age);
  }

  // 以前のCRUD課題：削除
  public void deleteStudent(int id) {
    studentRepository.deleteStudent(id);
  }

  // 以前のCRUD課題：全コース
  public List<StudentCourse> findAllStudentCourses() {
    return studentCourseRepository.findAll();
  }

  // 新規受講生情報とコース情報を登録
  @Transactional
  public void registerNewStudent(StudentDetail studentDetail) {
    Student student = studentDetail.getStudent();
    StudentCourse studentCourse = studentDetail.getStudentCourseInput();
    validateCourseDates(studentCourse);

    // 受講生情報を登録
    studentRepository.registerNewStudent(student);

    // 自動採番された受講生IDをコース情報に設定
    studentCourse.setStudentId(student.getId());

    // コース情報を登録
    studentCourseRepository.registerStudentCourse(studentCourse);

    // 申込状況を「仮申込」で登録
    ApplicationStatus applicationStatus = new ApplicationStatus();
    applicationStatus.setStudentCourseId(studentCourse.getId());
    applicationStatus.setStatus("仮申込");

    applicationStatusRepository.registerApplicationStatus(applicationStatus);
  }

  @Transactional
  public void registerStudentCourse(StudentCourse studentCourse) throws TestException {

    if (studentCourse.getStudentId() == null) {
      throw new IllegalArgumentException("受講生IDを入力してください。");
    }

    findStudentById(studentCourse.getStudentId());
    validateCourseDates(studentCourse);

    studentCourseRepository.registerStudentCourse(studentCourse);

    ApplicationStatus applicationStatus = new ApplicationStatus();
    applicationStatus.setStudentCourseId(studentCourse.getId());
    applicationStatus.setStatus("仮申込");

    applicationStatusRepository.registerApplicationStatus(applicationStatus);
  }

  // IDで受講生を検索
  public Student findStudentById(Integer id) throws TestException {
    Student student = studentRepository.findStudentById(id);

    if (student == null) {
      throw new TestException(
          "指定された受講生が見つかりません。ID: " + id
      );
    }

    return student;
  }

  // コース情報を更新
  @Transactional
  public void updateStudentCourse(StudentCourse studentCourse) {
    validateCourseDates(studentCourse);
    int updatedCount =
        studentCourseRepository.updateStudentCourse(studentCourse);

    if (updatedCount == 0) {
      throw new IllegalArgumentException(
          "指定されたコース情報が見つかりません。ID: " + studentCourse.getId()
      );
    }
  }

  // 申込状況を更新
  @Transactional
  public void updateApplicationStatus(ApplicationStatus applicationStatus) {

    // 更新可能な申込状況
    Set<String> allowedStatuses = Set.of(
        "仮申込",
        "本申込",
        "受講中",
        "受講終了"
    );

    // 申込状況が存在するか確認
    ApplicationStatus existingStatus =
        applicationStatusRepository.findByStudentCourseId(
            applicationStatus.getStudentCourseId()
        );

    if (existingStatus == null) {
      throw new IllegalArgumentException(
          "指定されたコースの申込状況が見つかりません。"
      );
    }

    // 申込状況の値を確認
    if (applicationStatus.getStatus() == null
        || !allowedStatuses.contains(applicationStatus.getStatus())) {
      throw new IllegalArgumentException(
          "指定できない申込状況です。"
      );
    }

    // 申込状況を更新
    int updatedCount =
        applicationStatusRepository.updateApplicationStatus(applicationStatus);

    if (updatedCount == 0) {
      throw new IllegalArgumentException(
          "申込状況を更新できませんでした。"
      );
    }
  }

  // コース情報を削除
  @Transactional
  public void deleteStudentCourse(Integer id) {

    // 先に申込状況を削除
    applicationStatusRepository.deleteApplicationStatusByStudentCourseId(id);

    // コース情報を削除
    int deletedCount = studentCourseRepository.deleteStudentCourse(id);

    if (deletedCount == 0) {
      throw new IllegalArgumentException(
          "指定されたコース情報が見つかりません。ID: " + id
      );
    }
  }

  // コース情報を一括更新
  @Transactional
  public void updateStudentCourses(List<StudentCourse> studentCourses) {
    if (studentCourses == null || studentCourses.isEmpty()) {
      throw new IllegalArgumentException(
          "更新するコース情報を指定してください。"
      );
    }

    for (StudentCourse studentCourse : studentCourses) {
      validateCourseDates(studentCourse);

      int updatedCount =
          studentCourseRepository.updateStudentCourse(studentCourse);

      if (updatedCount == 0) {
        throw new IllegalArgumentException(
            "指定されたコース情報が見つかりません。ID: "
                + studentCourse.getId()
        );
      }
    }
  }

  // 受講生情報を更新
  public void updateStudentInfo(Student student) {
    int updatedCount = studentRepository.updateStudentInfo(student);

    if (updatedCount == 0) {
      throw new IllegalArgumentException(
          "指定された受講生が見つからないか、すでに削除されています。ID: " + student.getId()
      );
    }
  }

  // 受講生情報を論理削除
  public void deleteStudentInfo(Integer id) {
    int deletedCount = studentRepository.deleteStudentInfo(id);

    if (deletedCount == 0) {
      throw new IllegalArgumentException(
          "指定された受講生が見つからないか、すでに削除されています。ID: " + id
      );
    }
  }

  // コース開始日と終了予定日の整合性チェック
  private void validateCourseDates(StudentCourse studentCourse) {

    if (studentCourse.getStartDate() == null) {
      throw new IllegalArgumentException("開始日を入力してください。");
    }

    if (studentCourse.getExpectedEndDate() == null) {
      throw new IllegalArgumentException("終了予定日を入力してください。");
    }

    if (studentCourse.getExpectedEndDate()
        .isBefore(studentCourse.getStartDate())) {
      throw new IllegalArgumentException(
          "終了予定日は開始日以降の日付を指定してください。"
      );
    }
  }
}
