package com.laundry.catalog.domain;

/** Mẫu Prototype: đối tượng tự nhân bản chính nó. */
public interface Prototype<T> {
    T copy();
}
