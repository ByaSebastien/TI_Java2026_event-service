package be.bstorm.eventservice.models.address.responses;

import be.bstorm.eventservice.entities.Address;

public record AddressResponse(
        String formattedAddress,
        String latitude,
        String longitude
) {

    public static AddressResponse fromAddress(Address a) {
        return new AddressResponse(
                a.getFormattedAddress(),
                a.getLatitude(),
                a.getLongitude()
        );
    }
}
