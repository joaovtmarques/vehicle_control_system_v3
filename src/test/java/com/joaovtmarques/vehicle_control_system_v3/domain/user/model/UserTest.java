package com.joaovtmarques.vehicle_control_system_v3.domain.user.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidMilitaryOrganizationException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidRankException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.InvalidUserDataException;

class UserTest {

  @Test
  @DisplayName("Deve criar usuário válido com authUserId (self-service) e sanitizar pontuação do CPF")
  void shouldCreateValidUserWithAuthUserIdAndSanitizeCpf() {
    UUID authUserId = UUID.randomUUID();
    User user = User.create(
        authUserId,
        authUserId,
        "  João Vitor Marques  ",
        "  Marques  ",
        Rank.SGT_3,
        "123.456.789-00",
        MilitaryOrganization.BATALHAO_INFANTARIA);

    assertNull(user.getId());
    assertEquals(authUserId, user.getAuthUserId());
    assertEquals(authUserId, user.getCreatedByAuthUserId());
    assertEquals("João Vitor Marques", user.getName());
    assertEquals("Marques", user.getWarName());
    assertEquals(Rank.SGT_3, user.getRank());
    assertEquals("3ºSgt", user.getRank().getDescription());
    assertEquals("12345678900", user.getCpf());
    assertEquals(MilitaryOrganization.BATALHAO_INFANTARIA, user.getMilitaryOrganization());
    assertEquals("6º BI Amv", user.getMilitaryOrganization().getDescription());
  }

  @Test
  @DisplayName("Deve permitir criar usuário sem authUserId (cadastro administrativo por Sargenteante/Admin)")
  void shouldCreateValidUserWithoutAuthUserId() {
    UUID adminAuthUserId = UUID.randomUUID();
    User user = User.create(
        null,
        adminAuthUserId,
        "Comandante Silva",
        "Cel Silva",
        Rank.CEL,
        "98765432100",
        MilitaryOrganization.COMANDO_BRIGADA);

    assertNull(user.getAuthUserId());
    assertEquals(adminAuthUserId, user.getCreatedByAuthUserId());
    assertEquals("Comandante Silva", user.getName());
    assertEquals("Cel Silva", user.getWarName());
    assertEquals(Rank.CEL, user.getRank());
    assertEquals("Cel", user.getRank().getDescription());
    assertEquals("98765432100", user.getCpf());
  }

  @Test
  @DisplayName("Deve lançar exceção quando createdByAuthUserId for nulo")
  void shouldThrowWhenCreatedByAuthUserIdIsNull() {
    assertThrows(InvalidUserDataException.class,
        () -> User.create(null, null, "Comandante Silva", "Cel Silva", Rank.CEL, "98765432100",
            MilitaryOrganization.COMANDO_BRIGADA));
  }

  @Test
  @DisplayName("Deve lançar exceção quando Rank for nulo")
  void shouldThrowWhenRankIsNull() {
    UUID operatorId = UUID.randomUUID();
    assertThrows(InvalidUserDataException.class,
        () -> User.create(operatorId, operatorId, "João", "Marques", null, "12345678900",
            MilitaryOrganization.COMANDO_BRIGADA));
  }

  @Test
  @DisplayName("Deve converter string case-insensitive para Rank")
  void shouldConvertStringToRank() {
    Rank rank = Rank.fromString("  sgt_3 ");
    assertEquals(Rank.SGT_3, rank);
    assertEquals("3ºSgt", rank.getDescription());
  }

  @Test
  @DisplayName("Deve lançar InvalidRankException para Posto/Graduação inexistente")
  void shouldThrowExceptionForInvalidRank() {
    assertThrows(InvalidRankException.class, () -> Rank.fromString("GENERAL_EXERCITO"));
  }

  @Test
  @DisplayName("Deve vincular conta de autenticação posteriormente via linkAuthAccount")
  void shouldLinkAuthAccountSuccessfully() {
    User user = User.restore(
        UUID.randomUUID(),
        null,
        UUID.randomUUID(),
        "Comandante Silva",
        "Cel Silva",
        Rank.CEL,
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
        UUID.randomUUID(),
        "Comandante Silva",
        "Cel Silva",
        Rank.CEL,
        "98765432100",
        MilitaryOrganization.COMANDO_BRIGADA);

    assertThrows(InvalidUserDataException.class, () -> user.linkAuthAccount(null));
  }

  @Test
  @DisplayName("Deve lançar exceção quando CPF não tiver 11 dígitos")
  void shouldThrowExceptionWhenCpfIsInvalid() {
    UUID authUserId = UUID.randomUUID();
    assertThrows(InvalidUserDataException.class,
        () -> User.create(authUserId, authUserId, "João", "Marques", Rank.CB, "12345",
            MilitaryOrganization.CIA_PREC));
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