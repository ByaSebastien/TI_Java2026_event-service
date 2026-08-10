package be.bstorm.eventservice.models.event.responses;

import be.bstorm.eventservice.entities.Event;

import java.time.LocalDateTime;

public record EventIndexResponse(
        Long id,
        String title,
        LocalDateTime date,
        Integer duration,
        String organizer,
        String image,
        String eventType
//        String address
) {

    public static EventIndexResponse fromEvent(Event e) {
        return new EventIndexResponse(
                e.getId(),
                e.getTitle(),
                e.getDate(),
                e.getDuration(),
                e.getOrganizer(),
                e.getImage(),
                e.getEventType().getName()
        );
    }
}
