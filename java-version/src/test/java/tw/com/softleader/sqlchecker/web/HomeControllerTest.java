package tw.com.softleader.sqlchecker.web;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class HomeControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void home_page_renders() throws Exception {
    MvcResult result =
        mockMvc
            .perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/"))
            .andReturn();

    Assertions.assertThat(result.getResponse().getStatus()).isEqualTo(200);
    Assertions.assertThat(result.getResponse().getContentAsString()).contains("SQL UPDATE");
  }
}
