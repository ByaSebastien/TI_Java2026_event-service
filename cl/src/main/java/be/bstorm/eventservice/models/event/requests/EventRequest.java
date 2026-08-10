package be.bstorm.eventservice.models.event.requests;

import be.bstorm.eventservice.entities.Address;
import be.bstorm.eventservice.entities.Event;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record EventRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull @Future LocalDateTime date,
        @NotNull Integer duration,
        @NotBlank String organizer,
        @NotNull Long eventTypeId,
        @NotNull String address,
        @NotNull String latitude,
        @NotNull String longitude
        ) {

        public Event toEvent() {
                return new Event(
                        title,
                        description,
                        date,
                        duration,
                        organizer,
                        eventTypeId,
                        new Address(address, latitude, longitude)
                );
        }
}
