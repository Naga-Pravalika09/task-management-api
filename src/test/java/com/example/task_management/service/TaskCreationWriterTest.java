package com.example.task_management.service;
import com.example.task_management.dto.*;
import com.example.task_management.exception.IdempotencyMismatchException;
import com.example.task_management.model.*;
import com.example.task_management.repository.*;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import java.time.*;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TaskCreationWriterTest {
 private final Clock clock=Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"),ZoneOffset.UTC);
 private TaskRequestDTO request(){return new TaskRequestDTO(" t "," d ",TaskStatus.TODO,2,LocalDate.of(2026,2,1));}
 private TaskResponseDTO response(){return new TaskResponseDTO(4,"t","d",TaskStatus.TODO,2,"user",null,null,null);}
 private TaskCreationWriter writer(TaskService tasks,TaskIdempotencyRepository keys,EmailJobRepository jobs,UserRepository users,ObjectMapper mapper){return new TaskCreationWriter(tasks,keys,jobs,users,mapper,clock);}
 @Test void firstCreationStoresTaskResponseAndJobAtomically(){var tasks=mock(TaskService.class);var keys=mock(TaskIdempotencyRepository.class);var jobs=mock(EmailJobRepository.class);var users=mock(UserRepository.class);var mapper=mock(ObjectMapper.class);var u=new User("user","u@example.test");when(keys.findByOwnerIdAndKey(1,"key")).thenReturn(Optional.empty());when(tasks.addTask(any())).thenReturn(response());when(users.findById(2)).thenReturn(Optional.of(u));when(mapper.writeValueAsString(any())).thenReturn("body");assertEquals(4,writer(tasks,keys,jobs,users,mapper).create(1,"key",request(),"hash").getId());verify(keys).saveAndFlush(any(TaskIdempotencyRecord.class));verify(jobs).save(any(EmailJob.class));}
 @Test void matchingUnexpiredKeyReplaysStoredResponse(){var tasks=mock(TaskService.class);var keys=mock(TaskIdempotencyRepository.class);var record=new TaskIdempotencyRecord();record.setRequestHash("hash");record.setResponseJson("body");record.setExpiresAt(clock.instant().plusSeconds(1));when(keys.findByOwnerIdAndKey(1,"key")).thenReturn(Optional.of(record));var mapper=mock(ObjectMapper.class);when(mapper.readValue("body",TaskResponseDTO.class)).thenReturn(response());var result=writer(tasks,keys,mock(EmailJobRepository.class),mock(UserRepository.class),mapper).create(1,"key",request(),"hash");assertEquals(4,result.getId());verifyNoInteractions(tasks);}
 @Test void mismatchRejectsAndExpiredRecordIsReplaced(){var tasks=mock(TaskService.class);var keys=mock(TaskIdempotencyRepository.class);var jobs=mock(EmailJobRepository.class);var users=mock(UserRepository.class);var mapper=mock(ObjectMapper.class);var record=new TaskIdempotencyRecord();record.setRequestHash("different");record.setResponseJson("old");record.setExpiresAt(clock.instant().plusSeconds(1));when(keys.findByOwnerIdAndKey(1,"key")).thenReturn(Optional.of(record));var writer=writer(tasks,keys,jobs,users,mapper);assertThrows(IdempotencyMismatchException.class,()->writer.create(1,"key",request(),"hash"));record.setExpiresAt(clock.instant());when(tasks.addTask(any())).thenReturn(response());when(users.findById(2)).thenReturn(Optional.of(new User("user","u@example.test")));when(mapper.writeValueAsString(any())).thenReturn("new");assertEquals(4,writer.create(1,"key",request(),"hash").getId());verify(keys).delete(record);verify(keys).flush();}
 @Test void unsupportedDigestAlgorithmFailsClosed(){assertThrows(IllegalStateException.class,()->TaskCreationWriter.digest("not-an-algorithm",new byte[0]));}
}
