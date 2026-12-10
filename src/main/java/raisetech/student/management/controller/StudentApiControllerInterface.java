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
import raisetech.student.management.data.Student;
import raisetech.student.management.domain.ErrorResponse;
import raisetech.student.management.domain.StudentDetail;
import raisetech.student.management.exception.TestException;

@RequestMapping("/api")
@Tag(name = "受講生管理API", description = "受講生情報を管理するAPI")
public interface StudentApiControllerInterface {

  @Operation(
      summary = "受講生一覧取得",
      description = "受講生とコース情報を一覧で取得します。"
  )
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "受講生一覧の取得成功")
  })
  @GetMapping("/studentDetails")
  List<StudentDetail> getStudentDetails();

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
}
