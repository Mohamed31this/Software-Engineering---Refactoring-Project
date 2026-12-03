package com.github.derickfelix.bankapplication.export;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.derickfelix.bankapplication.service.ValidationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TableExporterTest {

    private static final TableData DATA = new TableData(List.of("Id", "Name", "Amount"), List.of(
            List.of("1", "Alice", "10.00"),
            List.of("2", "Bob; Jr", "-5.00")));

    private final TableExporter exporter = new TableExporter();

    @TempDir
    Path dir;

    @Test
    void csv_keepsOnlySelectedColumnsAndQuotesSeparators() throws IOException {
        Path file = exporter.export(DATA, List.of(1, 0), new CsvExportFormat(), dir.resolve("out.csv"));

        List<String> lines = Files.readAllLines(file);
        assertEquals(List.of("Id;Name", "1;Alice", "2;\"Bob; Jr\""), lines);
    }

    @Test
    void html_escapesSpecialCharacters() {
        TableData data = new TableData(List.of("Name"), List.of(List.of("<b>&")));

        String html = new HtmlExportFormat().render(data);

        assertTrue(html.contains("<td>&lt;b&gt;&amp;</td>"));
    }

    @Test
    void emptyTable_cannotBeExported() {
        TableData empty = new TableData(List.of("Id"), List.of());

        assertThrows(ValidationException.class,
                () -> exporter.export(empty, List.of(0), new CsvExportFormat(), dir.resolve("x.csv")));
    }

    @Test
    void noColumnSelected_isRejected() {
        assertThrows(ValidationException.class,
                () -> exporter.export(DATA, List.of(), new CsvExportFormat(), dir.resolve("x.csv")));
    }

    @Test
    void rowsWithWrongWidth_areRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new TableData(List.of("A", "B"), List.of(List.of("only one"))));
    }
}
