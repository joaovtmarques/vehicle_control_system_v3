package com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_all;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.Rank;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class ListAllUsersUseCaseImplTest {

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private ListAllUsersUseCaseImpl listAllUsersUseCase;

  @Test
  @DisplayName("Deve retornar a lista de todos os usuários cadastrados")
  void shouldReturnAllUsers() {
    User user1 = User.restore(
        UUID.randomUUID(),
        UUID.randomUUID(),
        UUID.randomUUID(),
        "João Vitor Marques",
        "Marques",
        Rank.SGT_3,
        "11111111111",
        MilitaryOrganization.COMANDO_BRIGADA);
    User user2 = User.restore(
        UUID.randomUUID(),
        null,
        UUID.randomUUID(),
        "Lucas Silva",
        "Silva",
        Rank.CB,
        "22222222222",
        MilitaryOrganization.BATALHAO_INFANTARIA);

    when(userRepository.findAll()).thenReturn(List.of(user1, user2));

    List<User> result = listAllUsersUseCase.execute();

    assertEquals(2, result.size());
    assertEquals("Marques", result.get(0).getWarName());
    assertEquals("Silva", result.get(1).getWarName());
    verify(userRepository, times(1)).findAll();
  }

  @Test
  @DisplayName("Deve retornar lista vazia quando não houver usuários cadastrados")
  void shouldReturnEmptyListWhenNoUsersExist() {
    when(userRepository.findAll()).thenReturn(Collections.emptyList());

    List<User> result = listAllUsersUseCase.execute();

    assertTrue(result.isEmpty());
    verify(userRepository, times(1)).findAll();
  }
}