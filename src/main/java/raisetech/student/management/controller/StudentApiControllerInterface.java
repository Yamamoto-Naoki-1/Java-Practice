package raisetech.student.management.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import raisetech.student.management.data.ApplicationStatus;
import raisetech.student.management.data.Student;
import raisetech.student.management.data.StudentCourse;
import raisetech.student.management.data.StudentSearchCriteria;
import raisetech.student.management.domain.ErrorResponse;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.exception.TestException;

@RequestMapping("/api")
@Tag(name = "受講生管理API", description = "受講生情報を管理するAPI")
public interface StudentApiControllerInterface {

  @Operation(
      summary = "受講生一覧取得・条件検索",
      description = "受講生とコース情報を一覧取得します。名前、市区町村、年齢の条件で絞り込むこともできます。"
  )
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "受講生一覧の取得成功")
  })
  @GetMapping("/studentDetails")
  List<StudentDetail> getStudentDetails(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String city,
      @RequestParam(required = false) Integer minAge,
      @RequestParam(required = false) Integer maxAge
  );

  @Operation(
      summary = "受講生ID検索",
      description = "指定されたIDの受講生情報を取得します。"
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "受講生情報の取得成功"
      ),
      @ApiResponse(
          responseCode = "404",
          description = "指定された受講生が見つかりません",
          content = @Content(
              mediaType = "application/json",
              schema = @Schema(implementation = ErrorResponse.class)
          )
      )
  })
  @GetMapping("/student/{id}")
  Student getStudentById(@PathVariable Integer id) throws TestException;

  @Operation(
      summary = "受講生登録",
      description = "受講生情報とコース情報を登録します。"
  )
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "受講生登録成功"),
      @ApiResponse(responseCode = "400", description = "入力内容が不正です")
  })
  @PostMapping("/student")
  String registerStudent(@Valid @RequestBody StudentDetail studentDetail);

  @Operation(
      summary = "既存受講生へのコース追加",
      description = "登録済みの受講生に新しいコース情報を追加します。"
  )
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "コース登録成功"),
      @ApiResponse(responseCode = "400", description = "入力内容が不正です"),
      @ApiResponse(responseCode = "404", description = "受講生が見つかりません")
  })
  @PostMapping("/student-courses")
  void registerStudentCourse(
      @Valid @RequestBody StudentCourse studentCourse
  ) throws TestException;

  @Operation(summary = "コース情報更新")
  @PutMapping("/student-courses/{id}")
  void updateStudentCourse(
      @PathVariable Integer id,
      @Valid @RequestBody StudentCourse studentCourse
  );

  @Operation(summary = "コース情報削除")
  @DeleteMapping("/student-courses/{id}")
  void deleteStudentCourse(@PathVariable Integer id);

  @Operation(summary = "コース情報一括更新")
  @PutMapping("/student-courses/bulk")
  void updateStudentCourses(
      @Valid @RequestBody List<StudentCourse> studentCourses
  );

  @Operation(summary = "申込状況更新")
  @PutMapping("/application-statuses/{studentCourseId}")
  void updateApplicationStatus(
      @PathVariable Integer studentCourseId,
      @Valid @RequestBody ApplicationStatus applicationStatus
  );
}
