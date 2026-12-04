package com.github.derickfelix.bankapplication.view.components;

import java.util.function.Function;

public record ColumnSpec<T>(String title, Function<T, String> value) {
}
