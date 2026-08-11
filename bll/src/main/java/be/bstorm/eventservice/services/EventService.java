package be.bstorm.eventservice.services;

import be.bstorm.eventservice.models.event.requests.EventRequest;
import be.bstorm.eventservice.models.event.responses.EventDetailsResponse;
import be.bstorm.eventservice.models.event.responses.EventIndexResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface EventService {

    EventDetailsResponse findById(Long id);
    Page<EventIndexResponse> findAll(Map<String, String> params, Pageable pageable);
    Long save(EventRequest request, MultipartFile image);
}
