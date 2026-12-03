package com.github.derickfelix.bankapplication.export;

public interface ExportFormat {

    String displayName();

    String extension();

    String render(TableData table);
}
