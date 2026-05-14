package com.example.optical.utils;

import java.util.UUID;

public class IdUtil {

    private IdUtil() {
    }

    public static String simpleUuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
