package raisetech.student.management.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.data.StudentSearchCriteria;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.exception.TestException;
import raisetech.student.management.service.StudentService;

@WebMvcTest(StudentApiController.class)
class StudentApiControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private StudentService service;

  @Test
  void 受講生IDを指定して受講生情報を取得できること() throws Exception {
    Student student = new Student();
    student.setId(1);
    student.setName("山田太郎");
    student.setFurigana("ヤマダタロウ");
    student.setEmail("taro.yamada@example.com");
    student.setAge(25);

    when(service.findStudentById(1)).thenReturn(student);

    mockMvc.perform(get("/api/student/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.name").value("山田太郎"))
        .andExpect(jsonPath("$.age").value(25));
  }

  @Test
  void 存在しない受講生IDを指定すると404が返ること() throws Exception {
    when(service.findStudentById(999999))
        .thenThrow(new TestException("指定された受講生が見つかりません。ID: 999999"));

    mockMvc.perform(get("/api/student/999999"))
        .andExpect(status().isNotFound())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message")
            .value("指定された受講生が見つかりません。ID: 999999"));
  }

  @Test
  void 受講生一覧を取得できること() throws Exception {
    Student student = new Student();
    student.setId(1);
    student.setName("山田太郎");
    student.setFurigana("ヤマダタロウ");
    student.setEmail("taro.yamada@example.com");
    student.setAge(25);

    StudentCourse course = new StudentCourse();
    course.setId(1);
    course.setStudentId(1);
    course.setCourseName("Javaコース");

    StudentDetail studentDetail = new StudentDetail();
    studentDetail.setStudent(student);
    studentDetail.setStudentCourse(List.of(course));

    when(service.searchStudentListWithCourse(any(StudentSearchCriteria.class)))
        .thenReturn(List.of(studentDetail));

    mockMvc.perform(get("/api/studentDetails"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].student.id").value(1))
        .andExpect(jsonPath("$[0].student.name").value("山田太郎"))
        .andExpect(jsonPath("$[0].studentCourse[0].courseName")
            .value("Javaコース"));
  }

  @Test
  void 受講生情報を登録できること() throws Exception {
    mockMvc.perform(post("/api/student")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "student": {
                    "name": "山田太郎",
                    "furigana": "ヤマダタロウ",
                    "email": "taro.yamada@example.com",
                    "age": 25
                  },
                  "studentCourseInput": {
                    "courseName": "Javaコース",
                    "startDate": "2026-12-19",
                    "expectedEndDate": "2027-06-19"
                  }
                }
                """))
        .andExpect(status().isOk())
        .andExpect(content().string("受講生を登録しました：山田太郎"));

    verify(service, times(1)).registerNewStudent(any(StudentDetail.class));
  }

  @Test
  void 氏名が空欄の場合は400エラーになること() throws Exception {
    mockMvc.perform(post("/api/student")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "student": {
                    "name": "",
                    "furigana": "ヤマダタロウ",
                    "email": "taro.yamada@example.com",
                    "age": 25
                  },
                  "studentCourseInput": {
                    "courseName": "Javaコース",
                    "startDate": "2026-12-19",
                    "expectedEndDate": "2027-06-19"
                  }
                }
                """))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void メールアドレスの形式が不正な場合は400エラーになること() throws Exception {
    mockMvc.perform(post("/api/student")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "student": {
                    "name": "山田太郎",
                    "furigana": "ヤマダタロウ",
                    "email": "invalid-email",
                    "age": 25
                  },
                  "studentCourseInput": {
                    "courseName": "Javaコース",
                    "startDate": "2026-12-19",
                    "expectedEndDate": "2027-06-19"
                  }
                }
                """))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void 年齢が120を超える場合は400エラーになること() throws Exception {
    mockMvc.perform(post("/api/student")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "student": {
                    "name": "山田太郎",
                    "furigana": "ヤマダタロウ",
                    "email": "taro.yamada@example.com",
                    "age": 121
                  },
                  "studentCourseInput": {
                    "courseName": "Javaコース",
                    "startDate": "2026-12-19",
                    "expectedEndDate": "2027-06-19"
                  }
                }
                """))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void コース名が空欄の場合は400エラーになること() throws Exception {
    mockMvc.perform(post("/api/student")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "student": {
                    "name": "山田太郎",
                    "furigana": "ヤマダタロウ",
                    "email": "taro.yamada@example.com",
                    "age": 25
                  },
                  "studentCourseInput": {
                    "courseName": "",
                    "startDate": "2026-12-19",
                    "expectedEndDate": "2027-06-19"
                  }
                }
                """))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void 既存受講生へのコース追加_APIから正常に登録できること() throws Exception {
    mockMvc.perform(post("/api/student-courses")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "studentId": 2,
                  "courseName": "AWSコース",
                  "startDate": "2027-01-01",
                  "expectedEndDate": "2027-06-01"
                }
                """))
        .andExpect(status().isOk());

    verify(service, times(1)).registerStudentCourse(any(StudentCourse.class));
  }

  @Test
  void 既存受講生へのコース追加_コース名が空欄なら400エラーになること()
      throws Exception {
    mockMvc.perform(post("/api/student-courses")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "studentId": 2,
                  "courseName": "",
                  "startDate": "2027-01-01",
                  "expectedEndDate": "2027-06-01"
                }
                """))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void 既存受講生へのコース追加_受講生IDが未入力なら400エラーになること()
      throws Exception {
    doThrow(new IllegalArgumentException("受講生IDを入力してください。"))
        .when(service).registerStudentCourse(any(StudentCourse.class));

    mockMvc.perform(post("/api/student-courses")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "courseName": "AWSコース",
                  "startDate": "2027-01-01",
                  "expectedEndDate": "2027-06-01"
                }
                """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 既存受講生へのコース追加_存在しない受講生なら404エラーになること()
      throws Exception {
    doThrow(new TestException("指定された受講生が見つかりません。ID: 999"))
        .when(service).registerStudentCourse(any(StudentCourse.class));

    mockMvc.perform(post("/api/student-courses")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                  "studentId": 999,
                  "courseName": "AWSコース",
                  "startDate": "2027-01-01",
                  "expectedEndDate": "2027-06-01"
                }
                """))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }
}
