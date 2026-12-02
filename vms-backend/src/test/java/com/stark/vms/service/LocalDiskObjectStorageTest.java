package com.stark.vms.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.util.StreamUtils;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LocalDiskObjectStorageTest {
    @TempDir Path tempDir;

    @Test
    void storesReadsAndDeletesFilesWithinConfiguredDirectory() throws IOException {
        LocalDiskObjectStorage storage = new LocalDiskObjectStorage(tempDir.toString());
        byte[] content = "vehicle document".getBytes();
        String key = "vehicle-documents/4/test-file";

        storage.upload(key, content);
        assertArrayEquals(content, StreamUtils.copyToByteArray(storage.download(key).getInputStream()));

        storage.delete(key);
        assertThrows(ResponseStatusException.class, () -> storage.download(key));
    }

    @Test
    void rejectsPathTraversalKeys() {
        LocalDiskObjectStorage storage = new LocalDiskObjectStorage(tempDir.toString());

        assertThrows(ResponseStatusException.class, () -> storage.upload("../outside", new byte[1]));
        assertThrows(ResponseStatusException.class, () -> storage.download("../outside"));
        assertThrows(ResponseStatusException.class, () -> storage.delete("../outside"));
    }
}
