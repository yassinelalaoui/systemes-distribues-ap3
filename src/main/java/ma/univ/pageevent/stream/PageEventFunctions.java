package ma.univ.pageevent.stream;

import ma.univ.pageevent.model.PageEvent;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Duration;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.concurrent.ThreadLocalRandom;
import java.time.Instant;

@Configuration
public class PageEventFunctions {
    @Bean
    public Consumer<PageEvent> pageEventConsumer() {
        return event -> System.out.printf("Événement reçu : page=%s, utilisateur=%s, durée=%d ms, date=%s%n",
                event.page(), event.user(), event.duration(), event.date());
    }

    @Bean
    public Supplier<PageEvent> pageEventSupplier() {
        return () -> new PageEvent("P" + ThreadLocalRandom.current().nextInt(1, 4),
                "U" + ThreadLocalRandom.current().nextInt(1, 4), Instant.now(),
                ThreadLocalRandom.current().nextLong(10, 1001));
    }

    @Bean
    public Function<KStream<String, PageEvent>, KStream<String, Long>> pageEventAnalytics() {
        return events -> events
                .groupBy((key, event) -> event.page(), Grouped.with(Serdes.String(), pageEventSerde()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)))
                .count(Materialized.as("count-store"))
                .toStream()
                .map((windowedPage, count) -> KeyValue.pair(windowedPage.key(), count));
    }

    private static org.apache.kafka.common.serialization.Serde<PageEvent> pageEventSerde() {
        var serializer = new org.springframework.kafka.support.serializer.JsonSerializer<PageEvent>();
        var deserializer = new org.springframework.kafka.support.serializer.JsonDeserializer<>(PageEvent.class);
        deserializer.addTrustedPackages("ma.univ.pageevent.model");
        deserializer.setUseTypeHeaders(false);
        return Serdes.serdeFrom(serializer, deserializer);
    }
}
