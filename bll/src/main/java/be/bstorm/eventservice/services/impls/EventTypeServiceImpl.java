package be.bstorm.eventservice.services.impls;

import be.bstorm.eventservice.EventTypeRepository;
import be.bstorm.eventservice.models.eventType.responses.EventTypeResponse;
import be.bstorm.eventservice.services.EventTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventTypeServiceImpl implements EventTypeService {

    private final EventTypeRepository eventTypeRepository;

    @Override
    public List<EventTypeResponse> getAll() {
        return eventTypeRepository.findAll()
                .stream()
                .map(EventTypeResponse::fromEventType)
                .toList();
    }
}
