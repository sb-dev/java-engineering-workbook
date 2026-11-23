package training.day03.spring.solution;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import training.day03.spring.shared.AccountLookup;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@Import(AccountController.class)
class AccountControllerReferenceCheck {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AccountLookup lookup;

    @Test
    void getAccountIdReturnsLabelAndDelegates() throws Exception {
        when(lookup.findLabel("A1")).thenReturn("Primary");
        mvc.perform(get("/accounts/A1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Primary"));
        verify(lookup).findLabel("A1");
    }

    @Test
    void anotherAccountIdIsPassedThrough() throws Exception {
        when(lookup.findLabel("B2")).thenReturn("Savings");
        mvc.perform(get("/accounts/B2"))
                .andExpect(status().isOk())
                .andExpect(content().string("Savings"));
        verify(lookup).findLabel("B2");
    }
}
