package com.joaovtmarques.vehicle_control_system_v3.domain.user.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidMilitaryOrganizationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidUserDataException;

class UserTest {

  @Test
  @DisplayName("Deve criar usuário válido e sanitizar pontuação do CPF")
  void shouldCreateValidUserAndSanitizeCpf() {
    UUID id = UUID.randomUUID();
    User user = User.create(
        id,
        "  João Vitor Marques  ",
        "  Marques  ",
        "123.456.789-00",
        MilitaryOrganization.BATALHAO_INFANTARIA);

    assertEquals(id, user.getId());
    assertEquals("João Vitor Marques", user.getName());
    assertEquals("Marques", user.getWarName());
    assertEquals("12345678900", user.getCpf());
    assertEquals(MilitaryOrganization.BATALHAO_INFANTARIA, user.getMilitaryOrganization());
    assertEquals("6º BI Amv", user.getMilitaryOrganization().getDescription());
  }

  @Test
  @DisplayName("Deve lançar exceção quando ID (JWT sub) for nulo")
  void shouldThrowExceptionWhenIdIsNull() {
    assertThrows(InvalidUserDataException.class,
        () -> User.create(null, "João", "Marques", "12345678900", MilitaryOrganization.COMANDO_BRIGADA));
  }

  @Test
  @DisplayName("Deve lançar exceção quando CPF não tiver 11 dígitos")
  void shouldThrowExceptionWhenCpfIsInvalid() {
    UUID id = UUID.randomUUID();
    assertThrows(InvalidUserDataException.class,
        () -> User.create(id, "João", "Marques", "12345", MilitaryOrganization.CIA_PREC));
  }

  @Test
  @DisplayName("Deve converter string case-insensitive para MilitaryOrganization")
  void shouldConvertStringToMilitaryOrganization() {
    MilitaryOrganization org = MilitaryOrganization.fromString("  pel_pe ");
    assertEquals(MilitaryOrganization.PEL_PE, org);
    assertEquals("12ª Pel PE", org.getDescription());
  }

  @Test
  @DisplayName("Deve lançar exceção para MilitaryOrganization inexistente")
  void shouldThrowExceptionForInvalidMilitaryOrganization() {
    assertThrows(InvalidMilitaryOrganizationException.class, () -> MilitaryOrganization.fromString("OM_INEXISTENTE"));
  }
}