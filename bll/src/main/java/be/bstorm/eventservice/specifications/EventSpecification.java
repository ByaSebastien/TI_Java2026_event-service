package be.bstorm.eventservice.specifications;

import be.bstorm.eventservice.entities.Event;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

public class EventSpecification {

    public static Specification<Event> joinEventType() {
        return ((root, query, criteriaBuilder) -> {
            if (Objects.requireNonNull(query).getResultType() != Long.class) {
                root.fetch("eventType", JoinType.LEFT);
            }
            return criteriaBuilder.conjunction();
        });
    }
}
