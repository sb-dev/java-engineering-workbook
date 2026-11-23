package training.day06.spring.exercise;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import training.day06.spring.common.TransactionRecord;
import training.day06.spring.common.TransactionService;

/** Only a wiring/setup check. The learner must still write HTTP error tests. */
@WebMvcTest(TransactionController.class)
class SpringEnvironmentTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    TransactionService service;

    @Test
    void providedControllerAndMockedServiceWork() throws Exception {
        given(service.findById("txn-001"))
                .willReturn(new TransactionRecord("txn-001", "account-A", 450L));
        mvc.perform(get("/transactions/txn-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("txn-001"));
    }
}
