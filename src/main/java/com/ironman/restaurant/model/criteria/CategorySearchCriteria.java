package com.ironman.restaurant.model.criteria;

import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;

public record CategorySearchCriteria(String name, String description, Page page, Sort sort) {}
