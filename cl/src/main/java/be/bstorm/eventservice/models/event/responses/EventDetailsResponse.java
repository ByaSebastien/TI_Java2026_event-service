package be.bstorm.eventservice.models.event.responses;

import be.bstorm.eventservice.entities.Event;
import be.bstorm.eventservice.models.address.responses.AddressResponse;
import be.bstorm.eventservice.models.eventType.responses.EventTypeResponse;

import java.time.LocalDateTime;

public record EventDetailsResponse(
        Long id,
        String title,
        String description,
        LocalDateTime date,
        Integer duration,
        String image,
        String organizer,
        AddressResponse address,
        EventTypeResponse eventType
) {

    public static EventDetailsResponse fromEvent(Event e) {
        return new EventDetailsResponse(
                e.getId(),
                e.getTitle(),
                e.getDescription(),
                e.getDate(),
                e.getDuration(),
                e.getImage(),
                e.getOrganizer(),
                AddressResponse.fromAddress(e.getAddress()),
                EventTypeResponse.fromEventType(e.getEventType())
        );
    }
}
