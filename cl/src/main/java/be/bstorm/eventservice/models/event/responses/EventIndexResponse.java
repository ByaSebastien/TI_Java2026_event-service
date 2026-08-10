package be.bstorm.eventservice.models.event.responses;

import be.bstorm.eventservice.entities.Event;
import be.bstorm.eventservice.models.eventType.responses.EventTypeResponse;

import java.time.LocalDateTime;

public record EventIndexResponse(
        Long id,
        String title,
        LocalDateTime date,
        String organizer,
        String image,
        EventTypeResponse eventType,
        String address
) {

    public static EventIndexResponse fromEvent(Event e) {
        return new EventIndexResponse(
                e.getId(),
                e.getTitle(),
                e.getDate(),
                e.getOrganizer(),
                e.getImage(),
                EventTypeResponse.fromEventType(e.getEventType()),
                e.getAddress().getFormattedAddress()
        );
    }
}
