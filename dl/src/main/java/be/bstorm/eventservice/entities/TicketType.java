package be.bstorm.eventservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TicketType extends BaseEntity<Long> {

    @Column(nullable = false, length = 100)
    @Getter
    @Setter
    private String name;

    @Column(nullable = false)
    @Getter
    @Setter
    private Integer price;

    @Column(nullable = false)
    @Getter
    @Setter
    private Integer quantity;

    @Column(nullable = false)
    @Getter
    @Setter
    private Integer quantitySold;

    @Column(name = "event_id", nullable = false, insertable = false, updatable = false)
    @Getter
    @Setter
    private Long eventId;

    @ManyToOne(
            fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE}
    )
    @Getter
    @Setter
    @JoinColumn(name = "event_id")
    private Event event;
}
