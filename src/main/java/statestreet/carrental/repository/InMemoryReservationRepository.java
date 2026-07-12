package statestreet.carrental.repository;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import statestreet.carrental.entity.Reservation;
import statestreet.carrental.enums.CarType;

@Repository
public class InMemoryReservationRepository implements ReservationRepository {

  private final Map<UUID, Reservation> storage = new ConcurrentHashMap<>();

  @Override
  public Reservation save(Reservation reservation) {
    storage.put(reservation.id(), reservation);
    return reservation;
  }

  @Override
  public List<Reservation> findByCarType(CarType carType) {
    return storage.values().stream()
        .filter(r -> r.carType() == carType)
        .toList();
  }
}
