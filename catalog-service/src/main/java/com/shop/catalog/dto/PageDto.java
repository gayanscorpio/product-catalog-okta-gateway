package com.shop.catalog.dto;

import java.io.Serializable;
import java.util.List;

public record PageDto<T>(List<T> items, int page, int size, long total) implements Serializable {
}
