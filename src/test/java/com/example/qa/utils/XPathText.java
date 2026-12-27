package com.example.qa.utils;

import java.util.Arrays;
import java.util.stream.Collectors;

/** Safely inserts a string, including both types of quotation marks, into XPath 1.0. */
public final class XPathText {
    private XPathText() {}
    public static String literal(String value) {
        if (!value.contains("'")) return "'" + value + "'";
        if (!value.contains("\"")) return "\"" + value + "\"";
        return "concat(" + Arrays.stream(value.split("'", -1))
                .map(part -> "'" + part + "'").collect(Collectors.joining(",\"'\",")) + ")";
    }
}
