package ma.univ.pageevent.web;

import ma.univ.pageevent.model.PageEvent;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PageEventControllerTest {
    @Test
    void publishesAWellFormedPageEvent() {
        StreamBridge bridge = mock(StreamBridge.class);
        when(bridge.send(eq("publishPageEvent-out-0"), any())).thenReturn(true);

        PageEvent event = new PageEventController(bridge).publish("P1", "T2");

        assertEquals("P1", event.page());
        assertTrue(event.user().matches("U[1-3]"));
        assertNotNull(event.date());
        assertTrue(event.duration() >= 10 && event.duration() <= 1000);
        verify(bridge).send("publishPageEvent-out-0", event);
    }

    @Test
    void rejectsInvalidPageNames() {
        StreamBridge bridge = mock(StreamBridge.class);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new PageEventController(bridge).publish("../admin", "T2"));
        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(bridge);
    }
}
