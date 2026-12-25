package com.example.task_management.service;
import com.example.task_management.dto.*;
import com.example.task_management.exception.*;
import com.example.task_management.model.*;
import com.example.task_management.repository.TaskIdempotencyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import tools.jackson.databind.ObjectMapper;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class TaskCreationServiceTest {
 private TaskRequestDTO request(){return new TaskRequestDTO("t","d",TaskStatus.TODO,2,null);}
 private TaskIdempotencyRecord record(String hash){var r=new TaskIdempotencyRecord();r.setRequestHash(hash);r.setResponseJson("cached");return r;}
 @Test void missingMalformedAndNonCanonicalUuidKeysAreRejected(){var s=new TaskCreationService(mock(TaskCreationWriter.class),mock(TaskIdempotencyRepository.class),mock(ObjectMapper.class));assertThrows(InvalidIdempotencyKeyException.class,()->s.create(1,null,request()));assertThrows(InvalidIdempotencyKeyException.class,()->s.create(1,"bad",request()));assertThrows(InvalidIdempotencyKeyException.class,()->s.create(1," 27a18daf-cf0b-48c2-b18a-9a3886043a19",request()));}
 @Test void lenientButNonCanonicalUuidIsRejected(){var s=new TaskCreationService(mock(TaskCreationWriter.class),mock(TaskIdempotencyRepository.class),mock(ObjectMapper.class));assertThrows(InvalidIdempotencyKeyException.class,()->s.create(1,"1-1-1-1-1",request()));}
 @Test void uniqueCollisionReplaysSameRequestAndRejectsDifferentRequest(){String key="27a18daf-cf0b-48c2-b18a-9a3886043a19";String hash=TaskCreationWriter.fingerprint(request());var writer=mock(TaskCreationWriter.class);var keys=mock(TaskIdempotencyRepository.class);var mapper=mock(ObjectMapper.class);var response=new TaskResponseDTO();when(writer.create(eq(1),eq(key),any(),anyString())).thenThrow(new DataIntegrityViolationException("constraint"));when(keys.findByOwnerIdAndKey(1,key)).thenReturn(Optional.of(record(hash)));when(mapper.readValue("cached",TaskResponseDTO.class)).thenReturn(response);var service=new TaskCreationService(writer,keys,mapper);assertSame(response,service.create(1,key,request()));var different=request();different.setTitle("other");assertThrows(IdempotencyMismatchException.class,()->service.create(1,key,different));}
 @Test void unrelatedUniqueConstraintIsRethrown(){String key="27a18daf-cf0b-48c2-b18a-9a3886043a19";var writer=mock(TaskCreationWriter.class);var keys=mock(TaskIdempotencyRepository.class);var error=new DataIntegrityViolationException("other");when(writer.create(eq(1),eq(key),any(),anyString())).thenThrow(error);var service=new TaskCreationService(writer,keys,mock(ObjectMapper.class));assertSame(error,assertThrows(DataIntegrityViolationException.class,()->service.create(1,key,request())));}
 @Test void fingerprintNormalizesOuterWhitespace(){var a=new TaskRequestDTO(" t "," d ",TaskStatus.TODO,2,null);var b=new TaskRequestDTO("t","d",TaskStatus.TODO,2,null);assertEquals(TaskCreationWriter.fingerprint(a),TaskCreationWriter.fingerprint(b));}
}
