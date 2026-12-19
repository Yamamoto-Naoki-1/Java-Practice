package raisetech.student.management.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.exception.TestException;
import raisetech.student.management.service.StudentService;

@Controller
public class StudentController {

  private final StudentService service;

  @Autowired
  public StudentController(StudentService service) {
    this.service = service;
  }

  // 今回の課題：受講生とコース情報を一覧画面に表示
  @GetMapping("/studentList")
  public String getStudentList(Model model) {
    model.addAttribute("studentList", service.searchStudentListWithCourse());
    return "studentList";
  }

  // 新規受講生登録画面
  @GetMapping("/registerstudent")
  public String registerStudent(Model model) {
    StudentDetail studentDetail = new StudentDetail();
    studentDetail.setStudent(new Student());
    studentDetail.setStudentCourseInput(new StudentCourse());

    model.addAttribute("studentDetail", studentDetail);
    return "registerStudent";
  }

  // 新規受講生情報とコース情報の登録
  @PostMapping("/registerstudent")
  public String registerStudent(StudentDetail studentDetail) {
    service.registerNewStudent(studentDetail);
    return "redirect:/studentList";
  }

  // IDで受講生情報を取得して更新画面を表示
  @GetMapping("/updatestudent/{id}")
  public String showUpdateStudent(@PathVariable Integer id, Model model) {
    try {
      Student student = service.findStudentById(id);

      StudentDetail studentDetail = new StudentDetail();
      studentDetail.setStudent(student);

      model.addAttribute("studentDetail", studentDetail);
      return "updateStudent";

    } catch (TestException e) {
      model.addAttribute("errorMessage", e.getMessage());
      return "redirect:/studentList";
    }
  }

  // 受講生情報を更新
  @PostMapping("/updatestudent")
  public String updateStudent(StudentDetail studentDetail) {
    service.updateStudentInfo(studentDetail.getStudent());
    return "redirect:/studentList";
  }

  // 受講生情報を論理削除
  @PostMapping("/deletestudent/{id}")
  public String deleteStudentInfo(@PathVariable Integer id) {
    service.deleteStudentInfo(id);
    return "redirect:/studentList";
  }

  // 今回の課題：Javaコース一覧
  @GetMapping("/studentsCourseList")
  @ResponseBody
  public List<StudentCourse> getStudentCourseList() {
    return service.findJavaCourseEnrollments();
  }

  // 以前のCRUD課題：全受講生
  @GetMapping("/students")
  public List<Student> getStudents() {
    return service.findAll();
  }

  // 以前のCRUD課題：全コース
  @GetMapping("/students-courses")
  public List<StudentCourse> getStudentCourses() {
    return service.findAllStudentCourses();
  }

  // 以前のCRUD課題：名前で検索
  @GetMapping("/student")
  public Student getStudent(@RequestParam String name) {
    return service.searchByName(name);
  }

  // 受講生とコース情報をまとめて検索
  @GetMapping("/studentDetails")
  public List<StudentDetail> getStudentDetails() {
    return service.searchStudentListWithCourse();
  }

  // 以前のCRUD課題：登録
  @PostMapping("/student")
  public void registerStudent(
      @RequestParam String name,
      @RequestParam int age
  ) {
    service.registerStudent(name, age);
  }

  // 以前のCRUD課題：更新
  @PutMapping("/student")
  public void updateStudent(
      @RequestParam int id,
      @RequestParam String name,
      @RequestParam int age
  ) {
    service.updateStudent(id, name, age);
  }

  // 以前のCRUD課題：削除
  @DeleteMapping("/student")
  public void deleteStudent(@RequestParam int id) {
    service.deleteStudent(id);
  }
}
