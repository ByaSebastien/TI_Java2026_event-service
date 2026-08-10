package be.bstorm.eventservice.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode(callSuper = true, of = {"userId", "eventId"}) @ToString(callSuper = true, of = {"userId", "eventId"})
public class Ticket extends BaseEntity<Long> {

    @Column(name = "event_id", nullable = false, insertable = false, updatable = false)
    private Long eventId;

    @Column(name = "ticket_type_id", nullable = false,insertable = false, updatable = false)
    private Long ticketTypeId;

    @Column(name = "user_id", insertable = false, updatable = false)
    private Long userId;

    @ManyToOne(
            fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE}
    )
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @ManyToOne(
            fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE}
    )
    @JoinColumn(name = "ticket_type_id", nullable = false)
    private TicketType ticketType;

    @ManyToOne(
            fetch = FetchType.LAZY,
            cascade = {CascadeType.MERGE}
    )
    @JoinColumn(name = "user_id")
    private User user;
}
