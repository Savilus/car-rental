package statestreet.carrental.entity;

import java.time.LocalDateTime;

import statestreet.carrental.enums.CarType;

public record ReservationRequest(
    CarType carType,
    LocalDateTime startDateTime,
    int numberOfDays
) {
  public ReservationRequest {
    if (numberOfDays <= 0) {
      throw new IllegalArgumentException("numberOfDays must be positive");
    }
  }
}
