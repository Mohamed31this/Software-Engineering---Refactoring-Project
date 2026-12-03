package com.github.derickfelix.bankapplication.export;

import java.util.List;

public class HtmlExportFormat implements ExportFormat {

    @Override
    public String displayName() {
        return "HTML table";
    }

    @Override
    public String extension() {
        return "html";
    }

    @Override
    public String render(TableData table) {
        StringBuilder html = new StringBuilder()
                .append("<!DOCTYPE html>\n<html><head><meta charset=\"UTF-8\"><title>Zwei Bank export</title>")
                .append("<style>table{border-collapse:collapse}td,th{border:1px solid #999;padding:4px 8px}")
                .append("tr:nth-child(even){background:#eee}</style></head><body>\n<table>\n");
        appendRow(html, "th", table.headers());
        table.rows().forEach(row -> appendRow(html, "td", row));
        return html.append("</table>\n</body></html>\n").toString();
    }

    private static void appendRow(StringBuilder html, String cellTag, List<String> cells) {
        html.append("<tr>");
        cells.forEach(cell -> html.append('<').append(cellTag).append('>')
                .append(escape(cell)).append("</").append(cellTag).append('>'));
        html.append("</tr>\n");
    }

    static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
