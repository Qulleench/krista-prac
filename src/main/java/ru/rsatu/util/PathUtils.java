package ru.rsatu.util;

import java.io.File;

public final class PathUtils {

    private PathUtils() {}

    public static String getUploadDir() {
        return buildPath("my-app.upload-dir");
    }

    public static String getImagesDir() {
        return buildPath("my-app.images-dir");
    }

    private static String buildPath(String propertyName) {
        String baseDir = System.getProperty("jboss.home.dir");
        String subDir = System.getProperty(propertyName);

        if (baseDir == null || baseDir.isEmpty()) {
            throw new IllegalStateException(
                    "Системное свойство не задано. ");
        }
        if (subDir == null || subDir.isEmpty()) {
            throw new IllegalStateException(
                    "Системное свойство не задано.");
        }

        return baseDir + File.separator + subDir;
    }
}