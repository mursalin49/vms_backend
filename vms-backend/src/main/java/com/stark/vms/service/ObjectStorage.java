package com.stark.vms.service;

import org.springframework.core.io.Resource;

public interface ObjectStorage {
    void upload(String key, byte[] content);
    Resource download(String key);
    void delete(String key);
}
