package com.example.oosdtetrisgroup1.interfaces;

public interface JsonWriter<T> {
    /// @return true if the write succeeded, false otherwise
    boolean write(T t, String fn);
}
