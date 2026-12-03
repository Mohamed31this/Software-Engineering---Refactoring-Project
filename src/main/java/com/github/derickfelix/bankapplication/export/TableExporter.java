package com.github.derickfelix.bankapplication.export;

import com.github.derickfelix.bankapplication.service.ValidationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TableExporter {

    public Path export(TableData table, List<Integer> selectedColumns, ExportFormat format, Path target) {
        if (table.rows().isEmpty()) {
            throw new ValidationException("Could not export: there is no data.");
        }
        if (selectedColumns.isEmpty()) {
            throw new ValidationException("Please select at least one column.");
        }
        if (target == null) {
            throw new ValidationException("File path is empty!");
        }
        String content = format.render(table.select(selectedColumns));
        try {
            return Files.writeString(target, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + target, e);
        }
    }
}
