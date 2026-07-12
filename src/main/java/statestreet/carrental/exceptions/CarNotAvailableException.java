package statestreet.carrental.exceptions;

import statestreet.carrental.enums.CarType;

public class CarNotAvailableException extends RuntimeException {
  public CarNotAvailableException(CarType carType, String message) {
    super("No %s available: %s".formatted(carType, message));
  }
}
