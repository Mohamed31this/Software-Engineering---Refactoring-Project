package com.github.derickfelix.bankapplication.repository.jdbc;

final class SearchTerm {

    private static final long NO_ID = -1L;

    private SearchTerm() {
    }

    static String likePattern(String term) {
        return "%" + normalize(term).toUpperCase() + "%";
    }

    static long idOrNone(String term) {
        String value = normalize(term);
        if (value.isEmpty() || !value.chars().allMatch(Character::isDigit) || value.length() > 18) {
            return NO_ID;
        }
        return Long.parseLong(value);
    }

    private static String normalize(String term) {
        return term == null ? "" : term.trim();
    }
}
