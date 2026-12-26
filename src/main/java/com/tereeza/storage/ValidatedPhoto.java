package com.tereeza.storage;

import com.tereeza.model.ImageType;

public record ValidatedPhoto(byte[] content, ImageType type) {
}
