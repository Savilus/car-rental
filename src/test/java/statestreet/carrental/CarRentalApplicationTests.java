package statestreet.carrental;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import statestreet.carrental.entity.Reservation;
import statestreet.carrental.entity.ReservationRequest;
import statestreet.carrental.enums.CarType;
import statestreet.carrental.service.CarRentalService;

@SpringBootTest
class CarRentalApplicationTests {

  @Autowired
  private CarRentalService carRentalService;

  @Test
  void contextLoads_andServiceIsWiredWithConfiguration() {
    LocalDateTime start = LocalDateTime.of(2026, 10, 1, 8, 0);
    Reservation reservation = carRentalService.reserve(
        new ReservationRequest(CarType.SEDAN, start, 2)
    );
    assertNotNull(reservation.id());
    assertEquals(CarType.SEDAN, reservation.carType());
  }

}
