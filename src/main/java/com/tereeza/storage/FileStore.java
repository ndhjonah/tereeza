package com.tereeza.storage;

public interface FileStore {

    String save(byte[] content, String extension);

    byte[] read(String key);

    void delete(String key);
}
