package com.github.derickfelix.bankapplication.export;

import java.util.List;

public record TableData(List<String> headers, List<List<String>> rows) {

    public TableData {
        headers = List.copyOf(headers);
        rows = rows.stream().map(List::copyOf).toList();
        for (List<String> row : rows) {
            if (row.size() != headers.size()) {
                throw new IllegalArgumentException("Every row must have " + headers.size() + " columns");
            }
        }
    }

    public TableData select(List<Integer> columns) {
        List<Integer> sorted = columns.stream().sorted().toList();
        List<String> newHeaders = sorted.stream().map(headers::get).toList();
        List<List<String>> newRows = rows.stream()
                .map(row -> sorted.stream().map(row::get).toList())
                .toList();
        return new TableData(newHeaders, newRows);
    }
}
