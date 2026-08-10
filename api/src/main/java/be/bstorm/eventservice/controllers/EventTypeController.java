package be.bstorm.eventservice.controllers;

import be.bstorm.eventservice.models.eventType.responses.EventTypeResponse;
import be.bstorm.eventservice.services.EventTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/event-type")
@RequiredArgsConstructor
@CrossOrigin("*")
public class EventTypeController {

    private final EventTypeService eventTypeService;


    @GetMapping
    public List<EventTypeResponse> getAll() {
        return eventTypeService.getAll();
    }
}
