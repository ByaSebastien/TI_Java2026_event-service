package be.bstorm.eventservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true, of = {})
@ToString(callSuper = true, of = {"title"})
public class Event extends BaseEntity<Long> {

    @Column(nullable = false, length = 100)
    @Getter
    @Setter
    private String title;

    @Column(nullable = false, length = 500)
    @Getter
    @Setter
    private String description;

    @Column(nullable = false)
    @Getter
    @Setter
    private LocalDateTime date;

    @Column(nullable = false)
    @Getter
    @Setter
    private Integer duration;

    @Column
    @Getter
    @Setter
    private String image;

    @Column(nullable = false)
    @Getter @Setter
    private String organizer;

    @Embedded
    @Getter
    @Setter
    private Address address;

    @Column(name = "event_type_id", nullable = false, insertable = false, updatable = false)
    @Getter @Setter
    private Long eventTypeId;

    @ManyToOne(
            fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE}
    )
    @JoinColumn(name = "event_type_id", nullable = false)
    @Getter
    @Setter
    private EventType eventType;

    public Event(String title, String description, LocalDateTime date, Integer duration, String organizer, Long eventTypeId, Address address) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.duration = duration;
        this.organizer = organizer;
        this.eventTypeId = eventTypeId;
        this.address = address;
    }
}
