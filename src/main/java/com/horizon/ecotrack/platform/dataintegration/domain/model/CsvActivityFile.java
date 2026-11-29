package com.horizon.ecotrack.platform.dataintegration.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reads a CSV file of activity data. The first line must be the header
 * {@code emissionSourceId,period,quantity,unit}; comma or semicolon are accepted as separators,
 * and with semicolon the quantity may use a decimal comma (spreadsheets in Spanish).
 */
public final class CsvActivityFile {
    public static final List<String> HEADER = List.of("emissionsourceid", "period", "quantity", "unit");
    public static final String TEMPLATE = "emissionSourceId,period,quantity,unit\n";
    public static final int MAX_ROWS = 5000;

    /** Rows read from the file and the rows that could not be read. */
    public record ParsedFile(List<ActivityRow> rows, List<RowIssue> issues) {
        public int totalRows() { return rows.size() + issues.size(); }
    }

    private CsvActivityFile() {}

    /**
     * @throws InvalidFileStructureException when the file is empty, the header is wrong or it has no data rows
     */
    public static ParsedFile parse(String content) {
        if (content == null || content.isBlank()) throw new InvalidFileStructureException("The file is empty");
        String text = content.startsWith("\uFEFF") ? content.substring(1) : content;
        String[] lines = text.split("\\r?\\n", -1);
        String headerLine = lines[0];
        char separator = headerLine.indexOf(';') >= 0 ? ';' : ',';
        List<String> header = split(headerLine, separator).stream()
                .map(column -> column.strip().toLowerCase(Locale.ROOT)).toList();
        if (!header.equals(HEADER)) {
            throw new InvalidFileStructureException(
                    "The header must be: emissionSourceId, period, quantity, unit (in this order)");
        }

        List<ActivityRow> rows = new ArrayList<>();
        List<RowIssue> issues = new ArrayList<>();
        for (int index = 1; index < lines.length; index++) {
            String line = lines[index];
            if (line.isBlank()) continue;
            int rowNumber = index + 1; // line of the file, as a spreadsheet shows it (the header is line 1)
            if (rows.size() + issues.size() >= MAX_ROWS) {
                throw new InvalidFileStructureException("The file can have at most " + MAX_ROWS + " rows");
            }
            List<String> columns = split(line, separator);
            if (columns.size() != HEADER.size()) {
                issues.add(new RowIssue(rowNumber, "The row must have 4 columns"));
                continue;
            }
            BigDecimal quantity = number(columns.get(2), separator);
            if (quantity == null) {
                issues.add(new RowIssue(rowNumber, "quantity must be a positive number"));
                continue;
            }
            ActivityRow row = new ActivityRow(rowNumber, columns.get(0).strip(), columns.get(1).strip(), quantity,
                    columns.get(3).strip());
            List<String> problems = ActivityRowRules.problemsOf(row);
            if (problems.isEmpty()) rows.add(row);
            else issues.add(new RowIssue(rowNumber, String.join("; ", problems)));
        }
        if (rows.isEmpty() && issues.isEmpty()) {
            throw new InvalidFileStructureException("The file has no data rows");
        }
        return new ParsedFile(rows, issues);
    }

    private static BigDecimal number(String value, char separator) {
        String text = value.strip();
        if (separator == ';') text = text.replace(',', '.');
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    /** Splits a CSV line, respecting values between double quotes. */
    private static List<String> split(String line, char separator) {
        List<String> columns = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == separator && !quoted) {
                columns.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        columns.add(current.toString());
        return columns;
    }
}
