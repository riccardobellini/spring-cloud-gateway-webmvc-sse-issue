package com.rbellini.api.controller;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
public class SseController {

    private static final Logger log = LoggerFactory.getLogger(SseController.class);

    public record EventDetails(
            @JsonProperty("eventId") UUID id,
            @JsonProperty("timestamp") Instant time,
            @JsonProperty("counter") int counter) {
    }

    @GetMapping("/stream-sse-mvc")
    public SseEmitter streamSseMvc() {
        SseEmitter emitter = new SseEmitter(-1L);
        ExecutorService sseMvcExecutor = Executors.newSingleThreadExecutor();
        emitter.onCompletion(() -> {
            log.info("Emitter has been closed");
        });
        emitter.onTimeout(() -> {
            log.info("Emitter has timed out");
        });
        emitter.onError(t -> {
            log.error("Emitter completed with error", t);
        });
        sseMvcExecutor.submit(() -> {
            for (int i = 0; true; i++) {
                final UUID id = UUID.randomUUID();
                SseEmitter.SseEventBuilder event = SseEmitter.event()
                        .data(new EventDetails(id, Instant.now(), i + 1))
                        .id(id.toString())
                        .name("sse event - mvc");
                log.info("Sending event. [counter={}]", i);
                emitter.send(event);
                Thread.sleep(1000);
            }
        });
        return emitter;
    }
}
