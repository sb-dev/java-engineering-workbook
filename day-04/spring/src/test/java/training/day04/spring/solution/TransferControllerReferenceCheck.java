package training.day04.spring.solution;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import training.day04.spring.shared.TransferService;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransferController.class)
@Import({TransferController.class, TransferAdvice.class})
class TransferControllerReferenceCheck {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TransferService service;

    @Test
    void createsTransferFromValidJson() throws Exception {
        when(service.create("A1", 250L)).thenReturn("transfer-123");
        mvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":\"A1\",\"amountPence\":250}"))
                .andExpect(status().isCreated())
                .andExpect(content().string("transfer-123"));
        verify(service).create("A1", 250L);
    }

    @Test
    void rejectsBlankAccountBeforeCallingService() throws Exception {
        mvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":\"   \",\"amountPence\":250}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void rejectsZeroAmountBeforeCallingService() throws Exception {
        mvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":\"A1\",\"amountPence\":0}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void rejectsNegativeAmountBeforeCallingService() throws Exception {
        mvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":\"A1\",\"amountPence\":-10}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void rejectsMalformedJsonBeforeCallingService() throws Exception {
        mvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void mapsServiceRejectionToConflictWithAdvice() throws Exception {
        when(service.create("A1", 250L)).thenThrow(new IllegalStateException("not allowed"));
        mvc.perform(post("/transfers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountId\":\"A1\",\"amountPence\":250}"))
                .andExpect(status().isConflict())
                .andExpect(content().string("transfer rejected"));
        verify(service).create("A1", 250L);
    }
}
