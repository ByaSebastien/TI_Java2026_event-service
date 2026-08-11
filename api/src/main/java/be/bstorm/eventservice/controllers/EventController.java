package be.bstorm.eventservice.controllers;

import be.bstorm.eventservice.models.event.requests.EventRequest;
import be.bstorm.eventservice.models.event.responses.EventDetailsResponse;
import be.bstorm.eventservice.models.event.responses.EventIndexResponse;
import be.bstorm.eventservice.services.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/event")
@CrossOrigin("*")
public class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<Page<EventIndexResponse>> findAll(
            @RequestParam(required = false) Map<String, String> params,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "date") String sort
            ){

        var eventPage = eventService.findAll(params, PageRequest.of(page, size, Sort.by(sort)));
        return ResponseEntity.ok(eventPage);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDetailsResponse> findById(@PathVariable Long id){
        var event = eventService.findById(id);
        return ResponseEntity.ok(event);
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<Void> save(
            @RequestPart @Valid EventRequest form,
            @RequestPart(required = false) MultipartFile image
    ) {
        var id = eventService.save(form, image);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();

        return ResponseEntity.created(uri).build();
    }
}
