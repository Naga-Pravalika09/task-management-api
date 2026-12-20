package com.example.task_management.service;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MockEmailHttpClientTest {
 private HttpServer server(int status) throws Exception {var s=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);s.createContext("/mock/email",exchange->{exchange.getRequestBody().close();exchange.sendResponseHeaders(status,-1);exchange.close();});s.start();return s;}
 private MockEmailHttpClient client(String base){var mapper=mock(ObjectMapper.class);when(mapper.writeValueAsString(any())).thenReturn("{}");return new MockEmailHttpClient(base,mapper);}
 @Test void sendsPostWithSuccessfulProviderStatus() throws Exception {var server=server(200);try{client("http://127.0.0.1:"+server.getAddress().getPort()).send("job-1","a@example.test","subject","body");}finally{server.stop(0);}}
 @Test void rejectsNonSuccessfulProviderStatus() throws Exception {var server=server(503);try{assertThrows(IllegalStateException.class,()->client("http://127.0.0.1:"+server.getAddress().getPort()).send("job-1","a@example.test","subject","body"));}finally{server.stop(0);}}
 @Test void interruptedCallRestoresInterruptFlag() {Thread.currentThread().interrupt();assertThrows(IllegalStateException.class,()->client("http://127.0.0.1:1").send("job-1","a@example.test","subject","body"));assertTrue(Thread.interrupted());}
 @Test void connectionFailureIsReportedWithoutResponseBody() {assertThrows(IllegalStateException.class,()->client("http://127.0.0.1:1").send("job-1","a@example.test","subject","body"));}
 @Test void acceptsOnlyTwoHundredStatuses(){assertFalse(MockEmailHttpClient.isSuccessfulStatus(199));assertTrue(MockEmailHttpClient.isSuccessfulStatus(200));assertTrue(MockEmailHttpClient.isSuccessfulStatus(299));assertFalse(MockEmailHttpClient.isSuccessfulStatus(300));}
}
