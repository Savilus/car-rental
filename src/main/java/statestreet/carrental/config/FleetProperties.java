package statestreet.carrental.config;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;
import statestreet.carrental.enums.CarType;

@Setter
@Getter
@ConfigurationProperties(prefix = "car-rental.fleet")
public class FleetProperties {
  private Map<CarType, Integer> capacity = new EnumMap<>(CarType.class);

  public int getCapacityFor(CarType carType) {
    Integer value = capacity.get(carType);
    if (value == null || value < 0) {
      throw new IllegalStateException("Missing or invalid fleet capacity for " + carType);
    }
    return value;
  }
}
