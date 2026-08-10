package be.bstorm.eventservice.services;

import be.bstorm.eventservice.models.eventType.responses.EventTypeResponse;

import java.util.List;

public interface EventTypeService {

    List<EventTypeResponse> getAll();
}
