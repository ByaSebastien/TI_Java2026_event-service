package be.bstorm.eventservice.services.impls;

import be.bstorm.eventservice.EventRepository;
import be.bstorm.eventservice.EventTypeRepository;
import be.bstorm.eventservice.models.event.requests.EventRequest;
import be.bstorm.eventservice.services.EventService;
import be.bstorm.eventservice.utils.FileUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final EventTypeRepository eventTypeRepository;
    private final FileUtils fileUtils;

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
