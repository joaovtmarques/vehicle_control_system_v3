package com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.InvalidVehicleDataException;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.exception.InvalidVehicleTypeException;

class VehicleTest {

  @Test
  @DisplayName("Deve criar veículo válido no padrão antigo e sanitizar placa com hífen e minúsculas")
  void shouldCreateValidVehicleWithLegacyPlate() {
    UUID userId = UUID.randomUUID();
    Vehicle vehicle = Vehicle.create(
        userId,
        "  abc-1234 ",
        "  Toyota Corolla  ",
        VehicleType.CAR,
        "  Preto  ");

    assertNull(vehicle.getId());
    assertEquals(userId, vehicle.getUserId());
    assertEquals("ABC1234", vehicle.getLicensePlate());
    assertEquals("Toyota Corolla", vehicle.getModel());
    assertEquals(VehicleType.CAR, vehicle.getType());
    assertEquals("Preto", vehicle.getColor());
  }

  @Test
  @DisplayName("Deve criar veículo válido no padrão Mercosul")
  void shouldCreateValidVehicleWithMercosulPlate() {
    UUID userId = UUID.randomUUID();
    Vehicle vehicle = Vehicle.create(
        userId,
        "abc1d23",
        "Honda CB 500F",
        VehicleType.MOTORCYCLE,
        "Vermelha");

    assertEquals("ABC1D23", vehicle.getLicensePlate());
    assertEquals(VehicleType.MOTORCYCLE, vehicle.getType());
  }

  @Test
  @DisplayName("Deve lançar exceção quando userId for nulo")
  void shouldThrowExceptionWhenUserIdIsNull() {
    assertThrows(InvalidVehicleDataException.class,
        () -> Vehicle.create(null, "ABC1234", "Gol", VehicleType.CAR, "Branco"));
  }

  @Test
  @DisplayName("Deve lançar exceção para formato de placa inválido")
  void shouldThrowExceptionForInvalidLicensePlate() {
    UUID userId = UUID.randomUUID();
    assertThrows(InvalidVehicleDataException.class,
        () -> Vehicle.create(userId, "1234-ABC", "Gol", VehicleType.CAR, "Branco"));
  }

  @Test
  @DisplayName("Deve converter string case-insensitive para VehicleType")
  void shouldConvertStringToVehicleType() {
    assertEquals(VehicleType.CAR, VehicleType.fromString("  car "));
    assertEquals(VehicleType.MOTORCYCLE, VehicleType.fromString("MOTORCYCLE"));
  }

  @Test
  @DisplayName("Deve lançar exceção para VehicleType inexistente")
  void shouldThrowExceptionForInvalidVehicleType() {
    assertThrows(InvalidVehicleTypeException.class, () -> VehicleType.fromString("CAMINHAO"));
  }
}