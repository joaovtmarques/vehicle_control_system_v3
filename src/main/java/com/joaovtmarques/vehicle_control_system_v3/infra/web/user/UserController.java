package com.joaovtmarques.vehicle_control_system_v3.infra.web.user;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.joaovtmarques.vehicle_control_system_v3.domain.user.exception.UserNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.User;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create.CreateUserCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create.CreateUserUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_all.ListAllUsersUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_cpf.FindUserByCpfQuery;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_cpf.FindUserByCpfUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_id.FindUserByIdUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.update.UpdateUserCommand;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.update.UpdateUserUseCase;
import com.joaovtmarques.vehicle_control_system_v3.infra.security.AuthenticatedUser;
import com.joaovtmarques.vehicle_control_system_v3.infra.web.user.dto.CreateUserRequest;
import com.joaovtmarques.vehicle_control_system_v3.infra.web.user.dto.UpdateUserRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

  private final CreateUserUseCase createUserUseCase;
  private final UpdateUserUseCase updateUserUseCase;
  private final FindUserByIdUseCase findUserByIdUseCase;
  private final FindUserByCpfUseCase findUserByCpfUseCase;
  private final ListAllUsersUseCase listAllUsersUseCase;

  public UserController(
      CreateUserUseCase createUserUseCase,
      UpdateUserUseCase updateUserUseCase,
      FindUserByIdUseCase findUserByIdUseCase,
      FindUserByCpfUseCase findUserByCpfUseCase,
      ListAllUsersUseCase listAllUsersUseCase) {
    this.createUserUseCase = createUserUseCase;
    this.updateUserUseCase = updateUserUseCase;
    this.findUserByIdUseCase = findUserByIdUseCase;
    this.findUserByCpfUseCase = findUserByCpfUseCase;
    this.listAllUsersUseCase = listAllUsersUseCase;
  }

  @PostMapping
  public ResponseEntity<User> create(
      @Valid @RequestBody CreateUserRequest request,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    User created = createUserUseCase.execute(new CreateUserCommand(
        request.authUserId(),
        authUser.authUserId(),
        request.name(),
        request.warName(),
        request.rank(),
        request.cpf(),
        request.militaryOrganization()));
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PutMapping("/{id}")
  public ResponseEntity<User> update(
      @PathVariable UUID id,
      @Valid @RequestBody UpdateUserRequest request) {
    User updated = updateUserUseCase.execute(new UpdateUserCommand(
        id,
        request.name(),
        request.warName(),
        request.rank(),
        request.militaryOrganization()));
    return ResponseEntity.ok(updated);
  }

  @GetMapping("/{id}")
  public ResponseEntity<User> findById(@PathVariable UUID id) {
    return ResponseEntity.ok(findUserByIdUseCase.execute(id));
  }

  @GetMapping("/cpf")
  public ResponseEntity<User> findByCpf(
      @RequestParam String cpf,
      @AuthenticationPrincipal AuthenticatedUser authUser) {
    User user = findUserByCpfUseCase.execute(new FindUserByCpfQuery(authUser.authUserId(), cpf))
        .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado para o CPF informado."));
    return ResponseEntity.ok(user);
  }

  @GetMapping
  public ResponseEntity<List<User>> findAll() {
    return ResponseEntity.ok(listAllUsersUseCase.execute());
  }
}