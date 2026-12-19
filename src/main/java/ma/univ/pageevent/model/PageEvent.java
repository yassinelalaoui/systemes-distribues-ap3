package ma.univ.pageevent.model;

import java.time.Instant;

public record PageEvent(String page, String user, Instant date, long duration) { }
