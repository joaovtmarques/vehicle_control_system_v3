package com.joaovtmarques.vehicle_control_system_v3.infra.storage;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFFooter;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.badge.port.BadgeDocumentGeneratorPort;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;

@Component
public class DocxBadgeGeneratorAdapter implements BadgeDocumentGeneratorPort {

  private final Path templatesRoot;

  public DocxBadgeGeneratorAdapter(
      @Value("${app.storage.badges-templates-dir:./templates/badges}") String templatesDir) {
    this.templatesRoot = Paths.get(templatesDir).toAbsolutePath().normalize();
  }

  @Override
  public byte[] generateDocx(
      VehicleType vehicleType,
      String rankDescription,
      String warName,
      MilitaryOrganization militaryOrganization,
      Integer badgeNumber,
      String licensePlate) {

    Path templatePath = this.templatesRoot
        .resolve(vehicleType.name() + ".docx")
        .normalize();

    if (!templatePath.startsWith(this.templatesRoot) || !Files.exists(templatePath)) {
      throw new BadgeNotFoundException(
          "Template de selo não encontrado para Tipo=" + vehicleType.name() + " em: " + templatePath);
    }

    Map<String, String> placeholders = Map.of(
        "{rank}", rankDescription,
        "{warName}", warName,
        "{militaryOrganization}", militaryOrganization.getDescription(),
        "{number}", String.valueOf(badgeNumber),
        "{plate}", licensePlate);

    try (InputStream is = Files.newInputStream(templatePath);
        XWPFDocument document = new XWPFDocument(is);
        ByteArrayOutputStream out = new ByteArrayOutputStream()) {

      replaceInParagraphs(document.getParagraphs(), placeholders);
      replaceInTables(document.getTables(), placeholders);

      for (XWPFHeader header : document.getHeaderList()) {
        replaceInParagraphs(header.getParagraphs(), placeholders);
        replaceInTables(header.getTables(), placeholders);
      }

      for (XWPFFooter footer : document.getFooterList()) {
        replaceInParagraphs(footer.getParagraphs(), placeholders);
        replaceInTables(footer.getTables(), placeholders);
      }

      document.write(out);
      return out.toByteArray();
    } catch (IOException e) {
      throw new RuntimeException("Falha ao gerar o documento .docx do selo.", e);
    }
  }

  private void replaceInTables(List<XWPFTable> tables, Map<String, String> placeholders) {
    for (XWPFTable table : tables) {
      for (XWPFTableRow row : table.getRows()) {
        for (XWPFTableCell cell : row.getTableCells()) {
          replaceInParagraphs(cell.getParagraphs(), placeholders);
          replaceInTables(cell.getTables(), placeholders);
        }
      }
    }
  }

  private void replaceInParagraphs(List<XWPFParagraph> paragraphs, Map<String, String> placeholders) {
    for (XWPFParagraph paragraph : paragraphs) {
      replaceInParagraph(paragraph, placeholders);
    }
  }

  private void replaceInParagraph(XWPFParagraph paragraph, Map<String, String> placeholders) {
    List<XWPFRun> runs = paragraph.getRuns();
    if (runs == null || runs.isEmpty()) {
      return;
    }

    StringBuilder fullText = new StringBuilder();
    for (XWPFRun run : runs) {
      String text = run.getText(0);
      if (text != null) {
        fullText.append(text);
      }
    }

    String originalText = fullText.toString();
    String replacedText = originalText;
    for (Map.Entry<String, String> entry : placeholders.entrySet()) {
      replacedText = replacedText.replace(entry.getKey(), entry.getValue());
    }

    if (!originalText.equals(replacedText)) {
      runs.get(0).setText(replacedText, 0);
      for (int i = 1; i < runs.size(); i++) {
        runs.get(i).setText("", 0);
      }
    }
  }
}