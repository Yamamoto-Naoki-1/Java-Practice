package raisetech.student.management.repository;

import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import raisetech.student.management.data.StudentCourse;

@Mapper
public interface StudentCourseRepository {

  @Select("SELECT * FROM students_courses")
  List<StudentCourse> findAll();

  // Javaコースの受講情報を検索
  @Select("SELECT * FROM students_courses WHERE course_name = 'Javaコース'")
  List<StudentCourse> findJavaCourseEnrollments();

  // 新規受講生のコース情報を登録
  @Insert("""
      INSERT INTO students_courses (
          student_id, course_name, start_date, expected_end_date
      ) VALUES (
          #{studentId}, #{courseName}, #{startDate}, #{expectedEndDate}
      )
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void registerStudentCourse(StudentCourse studentCourse);
}