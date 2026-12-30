package com.joaovtmarques.vehicle_control_system_v3.domain.document.usecase.upload;

import com.joaovtmarques.vehicle_control_system_v3.domain.document.model.Document;

public interface UploadDocumentUseCase {
  Document execute(UploadDocumentCommand command);
}