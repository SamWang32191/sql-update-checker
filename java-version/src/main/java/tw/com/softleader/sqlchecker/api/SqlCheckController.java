package tw.com.softleader.sqlchecker.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tw.com.softleader.sqlchecker.api.dto.CheckRequest;
import tw.com.softleader.sqlchecker.api.dto.CheckResult;
import tw.com.softleader.sqlchecker.checker.SqlUpdateCheckerService;

@RestController
class SqlCheckController {

  private final SqlUpdateCheckerService checkerService;

  SqlCheckController(SqlUpdateCheckerService checkerService) {
    this.checkerService = checkerService;
  }

  @PostMapping("/api/check")
  ResponseEntity<?> check(@RequestBody(required = false) CheckRequest request) {
    if (request == null || request.sql() == null || request.sql().isBlank()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(
              new ErrorResponse(
                  "Missing or invalid SQL content",
                  "Please provide SQL content in the \"sql\" field"));
    }

    String filename =
        request.filename() == null || request.filename().isBlank()
            ? "input.sql"
            : request.filename();
    CheckResult result = checkerService.check(filename, request.sql());
    return ResponseEntity.ok(result);
  }

  private record ErrorResponse(String error, String message) {}
}
