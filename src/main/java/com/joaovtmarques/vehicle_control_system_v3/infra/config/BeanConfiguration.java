package com.joaovtmarques.vehicle_control_system_v3.infra.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.repository.BadgeRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.approve.ApproveBadgeUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.create.CreateBadgeUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.create.CreateBadgeUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.delete.DeleteBadgeByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.find_all.ListBadgesUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.reject.RejectBadgeUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.usecase.request_deletion.RequestBadgeDeletionUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.port.FileStoragePort;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.repository.DocumentRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.delete.DeleteDocumentByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.find_by_id.FindDocumentByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.find_by_user.ListDocumentsByUserUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.upload.UploadDocumentUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.upload.UploadDocumentUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.repository.UserRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create.CreateUserUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.create.CreateUserUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_all.ListAllUsersUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_all.ListAllUsersUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_cpf.FindUserByCpfUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_cpf.FindUserByCpfUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_id.FindUserByIdUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.find_by_id.FindUserByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.update.UpdateUserUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.usecase.update.UpdateUserUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.repository.VehicleRepository;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.create.CreateVehicleUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.create.CreateVehicleUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.delete.DeleteVehicleByIdUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.delete.DeleteVehicleByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_all.ListAllVehiclesUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_all.ListAllVehiclesUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_id.FindVehicleByIdUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_id.FindVehicleByIdUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_license_plate.FindVehicleByLicensePlateUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.find_by_license_plate.FindVehicleByLicensePlateUseCaseImpl;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.update.UpdateVehicleUseCase;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.usecase.update.UpdateVehicleUseCaseImpl;

@Configuration
public class BeanConfiguration {

  // USER
  @Bean
  public CreateUserUseCase createUserUseCase(UserRepository userRepository) {
    return new CreateUserUseCaseImpl(userRepository);
  }

  @Bean
  public UpdateUserUseCase updateUserUseCase(UserRepository userRepository) {
    return new UpdateUserUseCaseImpl(userRepository);
  }

  @Bean
  public FindUserByIdUseCase findUserByIdUseCase(UserRepository userRepository) {
    return new FindUserByIdUseCaseImpl(userRepository);
  }

  @Bean
  public FindUserByCpfUseCase findUserByCpfUseCase(UserRepository userRepository) {
    return new FindUserByCpfUseCaseImpl(userRepository);
  }

  @Bean
  public ListAllUsersUseCase listAllUsersUseCase(UserRepository userRepository) {
    return new ListAllUsersUseCaseImpl(userRepository);
  }

  // VEHICLE
  @Bean
  public CreateVehicleUseCase createVehicleUseCase(
      VehicleRepository vehicleRepository,
      UserRepository userRepository) {
    return new CreateVehicleUseCaseImpl(vehicleRepository, userRepository);
  }

  @Bean
  public UpdateVehicleUseCase updateVehicleUseCase(
      VehicleRepository vehicleRepository,
      UserRepository userRepository) {
    return new UpdateVehicleUseCaseImpl(vehicleRepository, userRepository);
  }

  @Bean
  public DeleteVehicleByIdUseCase deleteVehicleByIdUseCase(
      VehicleRepository vehicleRepository,
      UserRepository userRepository) {
    return new DeleteVehicleByIdUseCaseImpl(vehicleRepository, userRepository);
  }

  @Bean
  public FindVehicleByIdUseCase findVehicleByIdUseCase(VehicleRepository vehicleRepository) {
    return new FindVehicleByIdUseCaseImpl(vehicleRepository);
  }

  @Bean
  public FindVehicleByLicensePlateUseCase findVehicleByLicensePlateUseCase(VehicleRepository vehicleRepository) {
    return new FindVehicleByLicensePlateUseCaseImpl(vehicleRepository);
  }

  @Bean
  public ListAllVehiclesUseCase listAllVehiclesUseCase(VehicleRepository vehicleRepository) {
    return new ListAllVehiclesUseCaseImpl(vehicleRepository);
  }

  // DOCUMENT
  @Bean
  public UploadDocumentUseCase uploadDocumentUseCase(
      DocumentRepository documentRepository,
      UserRepository userRepository,
      VehicleRepository vehicleRepository,
      FileStoragePort fileStoragePort) {
    return new UploadDocumentUseCaseImpl(documentRepository, userRepository, vehicleRepository, fileStoragePort);
  }

  @Bean
  public FindDocumentByIdUseCaseImpl findDocumentByIdUseCase(DocumentRepository documentRepository) {
    return new FindDocumentByIdUseCaseImpl(documentRepository);
  }

  @Bean
  public ListDocumentsByUserUseCaseImpl listDocumentsByUserUseCase(DocumentRepository documentRepository) {
    return new ListDocumentsByUserUseCaseImpl(documentRepository);
  }

  @Bean
  public DeleteDocumentByIdUseCaseImpl deleteDocumentByIdUseCase(
      DocumentRepository documentRepository,
      UserRepository userRepository,
      FileStoragePort fileStoragePort) {
    return new DeleteDocumentByIdUseCaseImpl(documentRepository, userRepository, fileStoragePort);
  }

  // BADGE
  @Bean
  public CreateBadgeUseCase createBadgeUseCase(
      BadgeRepository badgeRepository,
      VehicleRepository vehicleRepository,
      UserRepository userRepository) {
    return new CreateBadgeUseCaseImpl(badgeRepository, vehicleRepository, userRepository);
  }

  @Bean
  public ApproveBadgeUseCaseImpl approveBadgeUseCase(BadgeRepository badgeRepository) {
    return new ApproveBadgeUseCaseImpl(badgeRepository);
  }

  @Bean
  public RejectBadgeUseCaseImpl rejectBadgeUseCase(BadgeRepository badgeRepository) {
    return new RejectBadgeUseCaseImpl(badgeRepository);
  }

  @Bean
  public RequestBadgeDeletionUseCaseImpl requestBadgeDeletionUseCase(BadgeRepository badgeRepository) {
    return new RequestBadgeDeletionUseCaseImpl(badgeRepository);
  }

  @Bean
  public ListBadgesUseCaseImpl listBadgesUseCase(BadgeRepository badgeRepository) {
    return new ListBadgesUseCaseImpl(badgeRepository);
  }

  @Bean
  public DeleteBadgeByIdUseCaseImpl deleteBadgeByIdUseCase(BadgeRepository badgeRepository) {
    return new DeleteBadgeByIdUseCaseImpl(badgeRepository);
  }
}