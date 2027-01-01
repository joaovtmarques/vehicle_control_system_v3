package com.joaovtmarques.vehicle_control_system_v3.infra.storage;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.joaovtmarques.vehicle_control_system_v3.domain.badge.exception.BadgeNotFoundException;
import com.joaovtmarques.vehicle_control_system_v3.domain.user.model.MilitaryOrganization;
import com.joaovtmarques.vehicle_control_system_v3.domain.vehicle.model.VehicleType;

class DocxBadgeGeneratorAdapterTest {

  private DocxBadgeGeneratorAdapter generator;

  @BeforeEach
  void setUp() {
    generator = new DocxBadgeGeneratorAdapter("./templates/badges");
  }

  @Test
  @DisplayName("Deve gerar selo CAR.docx substituindo todos os placeholders")
  void shouldGenerateCarBadgeReplacingAllPlaceholders() throws IOException {
    byte[] generated = generator.generateDocx(
        VehicleType.CAR,
        "3ºSgt",
        "Marques",
        MilitaryOrganization.BATALHAO_INFANTARIA,
        42,
        "ABC1D23");

    assertNotNull(generated);
    assertTrue(generated.length > 0);

    String fullText = extractAllText(generated);

    assertTrue(fullText.contains("3ºSgt"));
    assertTrue(fullText.contains("Marques"));
    assertTrue(fullText.contains("6º BI Amv"));
    assertTrue(fullText.contains("42"));
    assertTrue(fullText.contains("ABC1D23"));

    assertFalse(fullText.contains("{rank}"));
    assertFalse(fullText.contains("{warName}"));
    assertFalse(fullText.contains("{militaryOrganization}"));
    assertFalse(fullText.contains("{number}"));
    assertFalse(fullText.contains("{plate}"));
  }

  @Test
  @DisplayName("Deve gerar selo MOTORCYCLE.docx substituindo todos os placeholders")
  void shouldGenerateMotorcycleBadgeReplacingAllPlaceholders() throws IOException {
    byte[] generated = generator.generateDocx(
        VehicleType.MOTORCYCLE,
        "Cel",
        "Silva",
        MilitaryOrganization.COMANDO_BRIGADA,
        7,
        "XYZ9K88");

    assertNotNull(generated);
    assertTrue(generated.length > 0);

    String fullText = extractAllText(generated);

    assertTrue(fullText.contains("Cel"));
    assertTrue(fullText.contains("Silva"));
    assertTrue(fullText.contains("7"));
    assertTrue(fullText.contains("XYZ9K88"));

    assertFalse(fullText.contains("{rank}"));
    assertFalse(fullText.contains("{warName}"));
    assertFalse(fullText.contains("{militaryOrganization}"));
    assertFalse(fullText.contains("{number}"));
    assertFalse(fullText.contains("{plate}"));
  }

  @Test
  @DisplayName("Deve lançar BadgeNotFoundException quando o diretório de templates não contiver o arquivo")
  void shouldThrowWhenTemplateDoesNotExist() {
    DocxBadgeGeneratorAdapter invalidGenerator = new DocxBadgeGeneratorAdapter("./templates/pasta_inexistente");

    assertThrows(BadgeNotFoundException.class, () -> invalidGenerator.generateDocx(
        VehicleType.CAR,
        "3ºSgt",
        "Marques",
        MilitaryOrganization.BATALHAO_INFANTARIA,
        1,
        "ABC1234"));
  }

  private String extractAllText(byte[] docxBytes) throws IOException {
    StringBuilder sb = new StringBuilder();
    try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(docxBytes))) {
      for (XWPFParagraph p : doc.getParagraphs()) {
        sb.append(p.getText()).append("\n");
      }
      extractTableText(doc.getTables(), sb);
    }
    return sb.toString();
  }

  private void extractTableText(List<XWPFTable> tables, StringBuilder sb) {
    for (XWPFTable table : tables) {
      for (XWPFTableRow row : table.getRows()) {
        for (XWPFTableCell cell : row.getTableCells()) {
          for (XWPFParagraph p : cell.getParagraphs()) {
            sb.append(p.getText()).append("\n");
          }
          extractTableText(cell.getTables(), sb);
        }
      }
    }
  }
}