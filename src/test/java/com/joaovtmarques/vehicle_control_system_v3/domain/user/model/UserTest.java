package com.joaovtmarques.vehicle_control_system_v3.domain.user.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidMilitaryOrganizationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidUserDataException;

class UserTest {

  @Test
  @DisplayName("Deve criar usuário válido com authUserId (self-service) e sanitizar pontuação do CPF")
  void shouldCreateValidUserWithAuthUserIdAndSanitizeCpf() {
    UUID authUserId = UUID.randomUUID();
    User user = User.create(
        authUserId,
        "  João Vitor Marques  ",
        "  Marques  ",
        "123.456.789-00",
        MilitaryOrganization.BATALHAO_INFANTARIA);

    assertNull(user.getId());
    assertEquals(authUserId, user.getAuthUserId());
    assertEquals("João Vitor Marques", user.getName());
    assertEquals("Marques", user.getWarName());
    assertEquals("12345678900", user.getCpf());
    assertEquals(MilitaryOrganization.BATALHAO_INFANTARIA, user.getMilitaryOrganization());
    assertEquals("6º BI Amv", user.getMilitaryOrganization().getDescription());
  }

  @Test
  @DisplayName("Deve permitir criar usuário sem authUserId (cadastro administrativo por Sargenteante/Admin)")
  void shouldCreateValidUserWithoutAuthUserId() {
    User user = User.create(
        null,
        "Comandante Silva",
        "Cel Silva",
        "98765432100",
        MilitaryOrganization.COMANDO_BRIGADA);

    assertNull(user.getAuthUserId());
    assertEquals("Comandante Silva", user.getName());
    assertEquals("Cel Silva", user.getWarName());
    assertEquals("98765432100", user.getCpf());
  }

  @Test
  @DisplayName("Deve vincular conta de autenticação posteriormente via linkAuthAccount")
  void shouldLinkAuthAccountSuccessfully() {
    User user = User.restore(
        UUID.randomUUID(),
        null,
        "Comandante Silva",
        "Cel Silva",
        "98765432100",
        MilitaryOrganization.COMANDO_BRIGADA);

    UUID newAuthUserId = UUID.randomUUID();
    user.linkAuthAccount(newAuthUserId);

    assertEquals(newAuthUserId, user.getAuthUserId());
  }

  @Test
  @DisplayName("Deve lançar exceção ao tentar vincular authUserId nulo")
  void shouldThrowWhenLinkingNullAuthAccount() {
    User user = User.restore(
        UUID.randomUUID(),
        null,
        "Comandante Silva",
        "Cel Silva",
        "98765432100",
        MilitaryOrganization.COMANDO_BRIGADA);

    assertThrows(InvalidUserDataException.class, () -> user.linkAuthAccount(null));
  }

  @Test
  @DisplayName("Deve lançar exceção quando CPF não tiver 11 dígitos")
  void shouldThrowExceptionWhenCpfIsInvalid() {
    UUID authUserId = UUID.randomUUID();
    assertThrows(InvalidUserDataException.class,
        () -> User.create(authUserId, "João", "Marques", "12345", MilitaryOrganization.CIA_PREC));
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