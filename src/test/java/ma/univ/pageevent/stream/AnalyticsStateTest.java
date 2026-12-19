package ma.univ.pageevent.stream;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import java.time.Instant;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class AnalyticsStateTest {
    @Test
    void storesTheLatestWindowCountByPageKey() {
        AnalyticsState state = new AnalyticsState();
        state.accept(MessageBuilder.withPayload(ByteBuffer.allocate(Long.BYTES).putLong(7L).array())
                .setHeader(KafkaHeaders.RECEIVED_KEY, "P1".getBytes(StandardCharsets.UTF_8)).build());

        var count = state.snapshot().get("P1");
        assertNotNull(count);
        assertEquals(7L, count.visits());
        assertTrue(count.updatedAt().isBefore(Instant.now().plusSeconds(1)));
    }
}
