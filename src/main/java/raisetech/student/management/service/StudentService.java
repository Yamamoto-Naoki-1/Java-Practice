package raisetech.student.management.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import raisetech.student.management.controller.converter.StudentConverter;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.exception.TestException;
import raisetech.student.management.repository.StudentCourseRepository;
import raisetech.student.management.repository.StudentRepository;

@Service
public class StudentService {

  private final StudentRepository studentRepository;
  private final StudentCourseRepository studentCourseRepository;
  private final StudentConverter converter;

  @Autowired
  public StudentService(
      StudentRepository studentRepository,
      StudentCourseRepository studentCourseRepository,
      StudentConverter converter
  ) {
    this.studentRepository = studentRepository;
    this.studentCourseRepository = studentCourseRepository;
    this.converter = converter;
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

    return converter.convertStudentDetails(students, studentsCourse);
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

    // 受講生情報を登録
    studentRepository.registerNewStudent(student);

    // 自動採番された受講生IDをコース情報に設定
    studentCourse.setStudentId(student.getId());

    // コース情報を登録
    studentCourseRepository.registerStudentCourse(studentCourse);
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

  // 受講生情報を更新
  public void updateStudentInfo(Student student) {
    studentRepository.updateStudentInfo(student);
  }
}
