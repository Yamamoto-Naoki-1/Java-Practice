package raisetech.student.management.repository;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import raisetech.student.management.data.Student;

@Mapper
public interface StudentRepository {

  // 以前のCRUD：全件検索
  @Select("SELECT * FROM student")
  List<Student> findAll();

  // 以前のCRUD：名前で検索
  @Select("SELECT * FROM student WHERE name = #{name}")
  Student searchByName(@Param("name") String name);

  // 以前のCRUD：登録
  @Insert("INSERT INTO student (name, age) VALUES (#{name}, #{age})")
  void registerStudent(@Param("name") String name, @Param("age") int age);

  // 以前のCRUD：更新
  @Update("UPDATE student SET name = #{newName}, age = #{age} WHERE id = #{id}")
  void updateStudent(
      @Param("id") int id,
      @Param("newName") String newName,
      @Param("age") int age
  );

  // 以前のCRUD：削除
  @Delete("DELETE FROM student WHERE id = #{id}")
  void deleteStudent(@Param("id") int id);

  // 今回の課題：30代の受講生を検索
  @Select("SELECT * FROM students WHERE age >= 30 AND age < 40")
  List<Student> searchStudentInTheirThirties();

  // 受講生管理システム用：キャンセルされていない受講生を検索
  @Select("SELECT * FROM students WHERE is_deleted = false")
  List<Student> findAllStudents();

  // 新規受講生情報の登録
  @Insert("""
      INSERT INTO students (
          name, furigana, nickname, email, city,
          age, gender, remark, is_deleted
      ) VALUES (
          #{name}, #{furigana}, #{nickname}, #{email}, #{city},
          #{age}, #{gender}, #{remark}, false
      )
      """)
  @Options(useGeneratedKeys = true, keyProperty = "id")
  void registerNewStudent(Student student);

  // IDで受講生を検索
  @Select("SELECT * FROM students WHERE id = #{id}")
  Student findStudentById(@Param("id") Integer id);

  // 受講生情報を更新
  @Update("""
    UPDATE students SET
        name = #{name},
        furigana = #{furigana},
        nickname = #{nickname},
        email = #{email},
        city = #{city},
        age = #{age},
        gender = #{gender},
        remark = #{remark},
        is_deleted = #{deleted}
    WHERE id = #{id}
    """)
  void updateStudentInfo(Student student);
}
