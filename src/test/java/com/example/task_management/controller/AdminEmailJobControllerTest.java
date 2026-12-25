package com.example.task_management.controller;
import com.example.task_management.TestSecurityEnvironment;
import com.example.task_management.model.*;
import com.example.task_management.security.JwtService;
import com.example.task_management.service.EmailJobStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminEmailJobController.class)
class AdminEmailJobControllerTest extends TestSecurityEnvironment {
 @Autowired MockMvc mvc;
 @MockitoBean EmailJobStore store;
 @MockitoBean JwtService jwtService;
 private EmailJob job(){var j=new EmailJob();j.setId(3L);j.setTaskId(5);j.setRecipient("r@example.test");j.setSubject("s");j.setStatus(EmailJobStatus.DEAD);j.setAttempts(5);j.setNextAttemptAt(Instant.parse("2026-01-01T00:00:00Z"));return j;}
 @Test void adminCanListStatusAndRetryJob() throws Exception {when(store.list(EmailJobStatus.DEAD)).thenReturn(List.of(job()));when(store.retry(3L)).thenReturn(job());mvc.perform(get("/api/admin/jobs?status=DEAD").with(user("admin").roles("ADMIN"))).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(3));mvc.perform(post("/api/admin/jobs/3/retry").with(user("admin").roles("ADMIN"))).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DEAD"));}
}
