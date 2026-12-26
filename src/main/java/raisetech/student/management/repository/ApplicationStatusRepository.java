package raisetech.student.management.repository;

import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import raisetech.student.management.data.ApplicationStatus;

@Mapper
public interface ApplicationStatusRepository {

  // コース登録時の申込状況を登録
  @Insert("""
      INSERT INTO application_statuses (
          student_course_id, status
      ) VALUES (
          #{studentCourseId}, #{status}
      )
      """)
  void registerApplicationStatus(ApplicationStatus applicationStatus);

  // コースIDから申込状況を検索
  @Select("""
      SELECT id, student_course_id, status
      FROM application_statuses
      WHERE student_course_id = #{studentCourseId}
      """)
  ApplicationStatus findByStudentCourseId(Integer studentCourseId);

  // 全申込状況を検索
  @Select("""
      SELECT id, student_course_id, status
      FROM application_statuses
      """)
  List<ApplicationStatus> findAll();

  // 申込状況を更新
  @Update("""
      UPDATE application_statuses
      SET status = #{status}
      WHERE student_course_id = #{studentCourseId}
      """)
  int updateApplicationStatus(ApplicationStatus applicationStatus);

  // コースIDに紐づく申込状況を削除
  @Delete("""
      DELETE FROM application_statuses
      WHERE student_course_id = #{studentCourseId}
      """)
  int deleteApplicationStatusByStudentCourseId(Integer studentCourseId);
}