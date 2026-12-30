package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.find_by_user;

import java.util.List;
import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;

public interface ListDocumentsByUserUseCase {

  List<Document> execute(UUID userId);

}
