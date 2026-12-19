package ma.univ.pageevent.stream;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AnalyticsState {
    public record PageCount(String page, long visits, Instant updatedAt) { }
    private final ConcurrentHashMap<String, PageCount> counts = new ConcurrentHashMap<>();

    public void accept(Message<byte[]> message) {
        Object key = message.getHeaders().get(KafkaHeaders.RECEIVED_KEY);
        byte[] payload = message.getPayload();
        if (key == null || payload == null || payload.length != Long.BYTES) return;
        String page = key instanceof byte[] bytes ? new String(bytes, StandardCharsets.UTF_8) : key.toString();
        counts.put(page, new PageCount(page, ByteBuffer.wrap(payload).getLong(), Instant.now()));
    }
    public Map<String, PageCount> snapshot() { return new TreeMap<>(counts); }
}
