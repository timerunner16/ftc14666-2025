package org.firstinspires.ftc.teamcode.util;

import java.io.File;
import java.util.Arrays;

public class MicroSDSearcher {
    public static String findMicroSD() {
        File storageFile = new File("/storage");
        if (storageFile.exists() && storageFile.isDirectory()) {
            File[] mountedFiles = storageFile.listFiles();
            if (mountedFiles == null) return null;
            for (File mountedFile : mountedFiles) {
                if (!mountedFile.exists()) continue;
                if (!mountedFile.isDirectory()) continue;
                if (mountedFile.getName().equals("sdcard")) continue;

                String[] internalFiles = mountedFile.list();
                if (internalFiles == null) continue;
                if (Arrays.asList(internalFiles).contains(".autoSD")) {
                    return mountedFile.getAbsolutePath();
                }
            }
        }
        return null;
    }
}
