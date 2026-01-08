package org.firstinspires.ftc.teamcode.util;

import java.io.File;
import java.util.Arrays;

public class MicroSDSearcher {
    private static String m_microSD;
    public static String findMicroSD() {
        if (m_microSD != null) return m_microSD;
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
                    m_microSD = mountedFile.getAbsolutePath();
                    return m_microSD;
                }
            }
        }
        return null;
    }
}
