package raisetech.student.management.repository;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentSearchCriteria;

@Mapper
public interface StudentRepository {

  // 以前のCRUD：全件検索
  List<Student> findAll();

  // 以前のCRUD：名前で検索
  Student searchByName(@Param("name") String name);

  // 以前のCRUD：登録
  void registerStudent(
      @Param("name") String name,
      @Param("age") int age
  );

  // 以前のCRUD：更新
  void updateStudent(
      @Param("id") int id,
      @Param("newName") String newName,
      @Param("age") int age
  );

  // 以前のCRUD：削除
  void deleteStudent(@Param("id") int id);

  // 30代の受講生を検索
  List<Student> searchStudentInTheirThirties();

  // キャンセルされていない受講生を検索
  List<Student> findAllStudents();

  // 検索条件を指定して受講生を検索
  List<Student> searchStudents(StudentSearchCriteria criteria);

  // 新規受講生情報の登録
  void registerNewStudent(Student student);

  // IDで受講生を検索
  Student findStudentById(@Param("id") Integer id);

  // 受講生情報を更新
  int updateStudentInfo(Student student);

  // 受講生情報の論理削除
  int deleteStudentInfo(@Param("id") Integer id);
}
