package be.bstorm.eventservice.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
@Getter
@Setter
public class Address {

    @Column(nullable = false)
    private String formattedAddress;

    @Column(nullable = false)
    private String latitude;

    @Column(nullable = false)
    private String longitude;
}
