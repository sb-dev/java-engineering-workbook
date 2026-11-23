package training.day06.spring.solution;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import training.day06.spring.common.TransactionNotFoundException;
import training.day06.spring.common.TransactionRecord;
import training.day06.spring.common.TransactionService;

/** Independent reference tests. They are not part of default mvn test selection. */
@ActiveProfiles("reference")
@WebMvcTest(TransactionController.class)
@Import(TransactionErrorAdvice.class)
class TransactionErrorReferenceCheck {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    TransactionService service;

    @Test
    void foundTransactionReturns200AndPayload() throws Exception {
        given(service.findById("txn-001"))
                .willReturn(new TransactionRecord("txn-001", "account-A", 450L));
        mvc.perform(get("/transactions/txn-001"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("txn-001"))
                .andExpect(jsonPath("$.accountId").value("account-A"))
                .andExpect(jsonPath("$.amount").value(450));
    }

    @Test
    void missingTransactionReturns404AndSafeError() throws Exception {
        given(service.findById("txn-999"))
                .willThrow(new TransactionNotFoundException("txn-999"));
        mvc.perform(get("/transactions/txn-999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value("TRANSACTION_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("No transaction was found."))
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.stackTrace").doesNotExist());
    }

    @Test
    void invalidTransactionIdReturns400AndSafeError() throws Exception {
        given(service.findById("invalid"))
                .willThrow(new IllegalArgumentException("Internal details must not escape"));
        mvc.perform(get("/transactions/invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("Transaction ID is invalid."))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }
}
