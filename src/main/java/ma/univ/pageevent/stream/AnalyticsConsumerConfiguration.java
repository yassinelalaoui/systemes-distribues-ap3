package ma.univ.pageevent.stream;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import java.util.function.Consumer;

@Configuration
public class AnalyticsConsumerConfiguration {
    @Bean
    public Consumer<Message<byte[]>> analyticsConsumer(AnalyticsState state) {
        return state::accept;
    }
}
