package training.day08.spring.solution;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import training.day08.spring.common.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes=TransferControllerReferenceCheck.ReferenceWebApplication.class)
@AutoConfigureMockMvc
class TransferControllerReferenceCheck {
    @Configuration(proxyBeanMethods=false)
    @EnableAutoConfiguration
    @Import({ReferenceTransferController.class,ApiExceptionHandler.class})
    static class ReferenceWebApplication {
        @Bean TransferService transferService() { return new TransferService(); }
    }
    @Autowired MockMvc mvc;
    private static final String REQUEST="{\"fromAccount\":\"A\",\"toAccount\":\"B\",\"amountMinor\":250}";

    @Test void createsTransferWith201() throws Exception {
        mvc.perform(post("/transfers").header("Idempotency-Key","create").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.fromAccount").value("A"))
                .andExpect(jsonPath("$.toAccount").value("B")).andExpect(jsonPath("$.amountMinor").value(250))
                .andExpect(jsonPath("$.transferId").isString());
    }
    @Test void identicalRetryReturns200AndTheSameBody() throws Exception {
        var first=mvc.perform(post("/transfers").header("Idempotency-Key","replay").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        mvc.perform(post("/transfers").header("Idempotency-Key","replay").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isOk()).andExpect(content().json(first));
    }
    @Test void sameKeyWithChangedAmountReturns409() throws Exception {
        mvc.perform(post("/transfers").header("Idempotency-Key","conflict").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isCreated());
        mvc.perform(post("/transfers").header("Idempotency-Key","conflict").contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST.replace("250","251"))).andExpect(status().isConflict());
    }
    @Test void missingHeaderReturns400() throws Exception {
        mvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON).content(REQUEST)).andExpect(status().isBadRequest());
    }
    @Test void blankHeaderReturns400() throws Exception {
        mvc.perform(post("/transfers").header("Idempotency-Key"," ").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isBadRequest());
    }
    @Test void nonpositiveAmountReturns400() throws Exception {
        mvc.perform(post("/transfers").header("Idempotency-Key","invalid-amount").contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST.replace("250","0"))).andExpect(status().isBadRequest());
    }
    @Test void blankAccountReturns400() throws Exception {
        mvc.perform(post("/transfers").header("Idempotency-Key","invalid-account").contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST.replace("\"A\"","\" \""))).andExpect(status().isBadRequest());
    }
    @Test void sameAccountsReturn400() throws Exception {
        mvc.perform(post("/transfers").header("Idempotency-Key","same-accounts").contentType(MediaType.APPLICATION_JSON)
                .content(REQUEST.replace("\"B\"","\"A\""))).andExpect(status().isBadRequest());
    }
    @Test void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/transfers").header("Idempotency-Key","malformed").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest());
    }
}
