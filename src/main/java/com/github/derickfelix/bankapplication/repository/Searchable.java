package com.github.derickfelix.bankapplication.repository;

import java.util.List;

public interface Searchable<T> {

    List<T> search(String term);
}
