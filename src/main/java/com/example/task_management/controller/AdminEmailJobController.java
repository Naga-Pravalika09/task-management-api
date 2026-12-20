package com.example.task_management.controller;
import com.example.task_management.dto.EmailJobResponseDTO;
import com.example.task_management.model.EmailJobStatus;
import com.example.task_management.service.EmailJobStore;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/admin/jobs")
public class AdminEmailJobController {
 private final EmailJobStore store;
 public AdminEmailJobController(EmailJobStore store){this.store=store;}
 @GetMapping public List<EmailJobResponseDTO> list(@RequestParam EmailJobStatus status){return store.list(status).stream().map(EmailJobResponseDTO::from).toList();}
 @PostMapping("/{id}/retry") public EmailJobResponseDTO retry(@PathVariable Long id){return EmailJobResponseDTO.from(store.retry(id));}
}
