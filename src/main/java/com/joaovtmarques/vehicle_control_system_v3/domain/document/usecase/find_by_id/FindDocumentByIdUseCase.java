package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.find_by_id;

import java.util.UUID;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;

public interface FindDocumentByIdUseCase {

  Document execute(UUID id);

}
