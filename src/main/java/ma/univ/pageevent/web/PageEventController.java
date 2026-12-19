package ma.univ.pageevent.web;

import ma.univ.pageevent.model.PageEvent;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/pageEvent")
public class PageEventController {
    private final StreamBridge streamBridge;
    public PageEventController(StreamBridge streamBridge) { this.streamBridge = streamBridge; }

    @PostMapping("/publish")
    public PageEvent publish(@RequestParam String name, @RequestParam(defaultValue = "T2") String topic) {
        if (!name.matches("[A-Za-z0-9_-]{1,80}") || !topic.matches("[A-Za-z0-9._-]{1,249}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom de page ou topic invalide");
        var event = new PageEvent(name, "U" + ThreadLocalRandom.current().nextInt(1, 4),
                Instant.now(), ThreadLocalRandom.current().nextLong(10, 1001));
        if (!streamBridge.send("publishPageEvent-out-0", event))
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Événement non publié");
        return event;
    }
}
