package be.bstorm.eventservice.services;

import be.bstorm.eventservice.models.event.requests.EventRequest;
import org.springframework.web.multipart.MultipartFile;

public interface EventService {

    Long save(EventRequest request, MultipartFile image);
}
