package com.github.derickfelix.bankapplication.export;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CsvExportFormat implements ExportFormat {

    private static final String SEPARATOR = ";";

    @Override
    public String displayName() {
        return "CSV (;)";
    }

    @Override
    public String extension() {
        return "csv";
    }

    @Override
    public String render(TableData table) {
        return Stream.concat(Stream.of(table.headers()), table.rows().stream())
                .map(this::line)
                .collect(Collectors.joining(System.lineSeparator(), "", System.lineSeparator()));
    }

    private String line(List<String> cells) {
        return cells.stream().map(CsvExportFormat::escape).collect(Collectors.joining(SEPARATOR));
    }

    static String escape(String cell) {
        String value = cell == null ? "" : cell;
        if (value.contains(SEPARATOR) || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
