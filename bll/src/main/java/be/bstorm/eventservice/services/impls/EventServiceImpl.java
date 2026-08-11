package be.bstorm.eventservice.services.impls;

import be.bstorm.eventService.SearchSpecification;
import be.bstorm.eventservice.EventRepository;
import be.bstorm.eventservice.EventTypeRepository;
import be.bstorm.eventservice.entities.Event;
import be.bstorm.eventservice.models.event.requests.EventRequest;
import be.bstorm.eventservice.models.event.responses.EventDetailsResponse;
import be.bstorm.eventservice.models.event.responses.EventIndexResponse;
import be.bstorm.eventservice.services.EventService;
import be.bstorm.eventservice.specifications.EventSpecification;
import be.bstorm.eventservice.utils.FileUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final EventTypeRepository eventTypeRepository;
    private final FileUtils fileUtils;

    @Override
    public EventDetailsResponse findById(Long id) {
        return EventDetailsResponse.fromEvent(eventRepository.findByIdWithCategory(id).orElseThrow());
    }

    @Override
    public Page<EventIndexResponse> findAll(Map<String, String> params, Pageable pageable) {
        List<Specification<Event>> specs = SearchSpecification.search(params);

        return eventRepository.findAll(
                Specification.allOf(specs)
                        .and(EventSpecification.joinEventType()),
                pageable
        ).map(EventIndexResponse::fromEvent);
    }

    @Override
    public Long save(EventRequest request, MultipartFile image) {

        var eventType = eventTypeRepository.findById(request.eventTypeId())
                // todo Custom exception
                .orElseThrow(() -> new IllegalArgumentException("Event type not found"));

        var event = request.toEvent();
        event.setEventType(eventType);

        if (image != null && !image.isEmpty()) {
            try {
                String imageName = fileUtils.saveImage(image);
                event.setImage(imageName);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save image", e);
            }
        }

        eventRepository.save(event);
        return event.getId();
    }
}
