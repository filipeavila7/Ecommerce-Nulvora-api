package com.nulvora.nulvora.upload.utils;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public class MediaUtils {

    public static String toPublicUrl(String path) {

        if (path == null || path.isBlank()) {
            return null;
        }

        return ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path(path.startsWith("/") ? path : "/" + path)
                .toUriString();
    }
}