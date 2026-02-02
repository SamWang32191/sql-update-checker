package tw.com.softleader.sqlchecker.api;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class SqlCheckControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void check_rejects_missing_sql() throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                        "/api/check")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"))
            .andReturn();

    Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(400);
    Assertions.assertThat(result.getResponse().getContentAsString())
        .contains("Missing or invalid SQL content");
  }

  @Test
  void check_returns_contract_shape() throws Exception {
    String req = "{\"sql\":\"UPDATE t SET a=1 WHERE id=1;\",\"filename\":\"x.sql\"}";
    MvcResult result =
        mockMvc
            .perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(
                        "/api/check")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(req))
            .andReturn();

    Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(200);
    String body = result.getResponse().getContentAsString();
    Assertions.assertThat(body).contains("\"file\":\"x.sql\"");
    Assertions.assertThat(body).contains("\"passed\"");
    Assertions.assertThat(body).contains("\"violations\"");
  }

  @Test
  void check_flags_update_without_where() throws Exception {
    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sql\":\"UPDATE t SET a=1;\",\"filename\":\"x.sql\"}"))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.passed")
                .value(false))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                    "$.violations[0].line")
                .value(1))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                    "$.violations[0].column")
                .value(1));
  }

  @Test
  void check_does_not_false_positive_when_update_is_long_but_has_where() throws Exception {
    String sql =
        "UPDATE public.mod_policy_remark SET seq_no = 4 "
            + "WHERE code = 'ending' AND policy_id = (SELECT id FROM public.mod_policy WHERE endst_policy_no = '188825EME200007');";
    String req = "{\"sql\":" + toJsonString(sql) + ",\"filename\":\"x.sql\"}";

    mockMvc
        .perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content(req))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.passed")
                .value(true))
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                    "$.violations.length()")
                .value(0));
  }

  private static String toJsonString(String raw) {
    return "\"" + raw.replace("\\\\", "\\\\\\\\").replace("\"", "\\\\\"") + "\"";
  }
}
