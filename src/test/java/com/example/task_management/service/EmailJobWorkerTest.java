package com.example.task_management.service;
import com.example.task_management.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.mockito.Mockito.*;
class EmailJobWorkerTest {
 private EmailJob job(){var j=new EmailJob();j.setId(8L);j.setRecipient("x@example.test");j.setSubject("s");j.setBody("b");j.setClaimToken("c");return j;}
 @Test void sendsWithJobIdAndMarksSuccess(){var store=mock(EmailJobStore.class);var client=mock(MockEmailHttpClient.class);when(store.claim()).thenReturn(List.of(job()));new EmailJobWorker(store,client).process();verify(client).send("8","x@example.test","s","b");verify(store).succeed(8L,"c");verify(store,never()).fail(anyLong(),anyString());}
 @Test void providerFailureMarksAttemptFailed(){var store=mock(EmailJobStore.class);var client=mock(MockEmailHttpClient.class);when(store.claim()).thenReturn(List.of(job()));doThrow(new IllegalStateException()).when(client).send(anyString(),anyString(),anyString(),anyString());new EmailJobWorker(store,client).process();verify(store).fail(8L,"c");verify(store,never()).succeed(anyLong(),anyString());}
 @Test void emptyBatchDoesNothing(){var store=mock(EmailJobStore.class);new EmailJobWorker(store,mock(MockEmailHttpClient.class)).process();verify(store).claim();}
}
