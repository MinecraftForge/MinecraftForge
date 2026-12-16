/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.minecraftforge.common.util;

import com.google.common.collect.Streams;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/// Utility to format data into a textual (markdown-compliant) table.
@ApiStatus.Internal
public class TextTable {
    private static Column column(String header) {
        return new Column(header);
    }

    private static Column column(String header, Alignment alignment) {
        return new Column(header, alignment);
    }

    private final List<Column> columns;
    private final List<Row> rows = new ArrayList<>();

    private TextTable(List<Column> columns) {
        this.columns = columns;
    }

    public static TextTable of(String... headers) {
        List<Column> columns = new ArrayList<>(headers.length);
        for (String header : headers)
            columns.add(column(header));
        return new TextTable(columns);
    }

    public String build(String lineEnding) {
        StringBuilder destination = new StringBuilder();
        append(destination, lineEnding);
        return destination.toString();
    }

    /**
     * Appends the data formatted as a table to the given string builder.
     * The padding character used for the column alignments is a single space (' '),
     * the separate between column headers and values is a dash ('-').
     * Note that you *have* to specify a line ending, '\n' isn't used by default.
     * <p>
     * The generated table is compliant with the markdown file format.
     *
     * @param destination a string builder to append the table to
     * @param lineEnding  the line ending to use for each row of the table
     */
    public void append(StringBuilder destination, String lineEnding) {
        List<String> headers = columns.stream().map(c -> c.formatHeader(" ")).collect(Collectors.toList());
        printRow(destination, headers);
        destination.append(lineEnding);
        printSeparators(destination);
        for (Row row : rows) {
            destination.append(lineEnding);
            printRow(destination, row.format(columns, " "));
        }
    }

    public void add(@NotNull Object... values) {
        if (values.length != columns.size())
            throw new IllegalArgumentException("Received wrong amount of values for table row, expected " + columns.size() + ", received " + values.length + ".");
        Row row = new Row();
        for (int i = 0; i < values.length; i++) {
            String value = Objects.toString(values[i]);
            row.values.add(value);
            columns.get(i).fit(value);
        }
        rows.add(row);
    }

    private void clear() {
        for (Column column : columns)
            column.resetWidth();
        rows.clear();
    }

    private List<Column> getColumns() {
        return Collections.unmodifiableList(columns);
    }

    private void printSeparators(StringBuilder destination) {
        destination.append('|');
        for (Column column : columns) {
            destination.append(column.alignment != Alignment.RIGHT ? ':' : ' ');
            destination.append(column.getSeparator('-'));
            destination.append(column.alignment != Alignment.LEFT ? ':' : ' ');
            destination.append('|');
        }
    }

    private void printRow(StringBuilder destination, List<String> values) {
        destination.append('|');
        for (String value : values) {
            destination.append(' ');
            destination.append(value);
            destination.append(' ');
            destination.append('|');
        }
    }

    private static class Column {
        private final String header;
        private int width;
        private final Alignment alignment;

        private Column(String header) {
            this(header, Alignment.LEFT);
        }

        private Column(String header, Alignment alignment) {
            this.header = header;
            this.width = header.length();
            this.alignment = alignment;
        }

        private String formatHeader(String padding) {
            return format(header, padding);
        }

        private String format(String value, String padding) {
            switch (alignment) {
                case LEFT:
                    return StringUtils.rightPad(value, width, padding);
                case RIGHT:
                    return StringUtils.leftPad(value, width, padding);
                default:
                    int length = value.length();
                    int left = (width - length) / 2;
                    int leftWidth = left + length;
                    return StringUtils.rightPad(StringUtils.leftPad(value, leftWidth, padding), width, padding);
            }
        }

        private String getSeparator(char character) {
            return StringUtils.leftPad("", width, character);
        }

        private void fit(String value) {
            if (value.length() > width)
                width = value.length();
        }

        private void resetWidth() {
            this.width = header.length();
        }

        private int getWidth() {
            return width;
        }
    }

    private static class Row {
        private final ArrayList<String> values = new ArrayList<>();

        private List<String> format(List<Column> columns, String padding) {
            if (columns.size() != values.size())
                throw new IllegalArgumentException("Received wrong amount of columns for table row, expected " + columns.size() + ", received " + values.size() + ".");
            return Streams.zip(values.stream(), columns.stream(), (v, c) -> c.format(v, padding)).collect(Collectors.toList());
        }
    }

    private enum Alignment {
        LEFT, CENTER, RIGHT
    }
}
