package ma.univ.pageevent.web;

import ma.univ.pageevent.stream.AnalyticsState;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {
    private final AnalyticsState state;
    public AnalyticsController(AnalyticsState state) { this.state = state; }

    @GetMapping("/snapshot")
    public Object snapshot() { return state.snapshot(); }

    @GetMapping(value="/events", produces=MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events() {
        SseEmitter emitter = new SseEmitter(0L);
        var scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "analytics-sse"); thread.setDaemon(true); return thread;
        });
        scheduler.scheduleAtFixedRate(() -> {
            try { emitter.send(SseEmitter.event().name("analytics").data(state.snapshot())); }
            catch (IOException | IllegalStateException ex) { scheduler.shutdown(); emitter.complete(); }
        }, 0, 1, TimeUnit.SECONDS);
        emitter.onCompletion(scheduler::shutdown); emitter.onTimeout(scheduler::shutdown);
        return emitter;
    }
}
