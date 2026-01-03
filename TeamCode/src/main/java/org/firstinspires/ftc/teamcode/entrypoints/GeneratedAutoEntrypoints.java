package org.firstinspires.ftc.teamcode.entrypoints;

import android.content.Context;
import android.content.res.AssetManager;

import com.qualcomm.robotcore.eventloop.opmode.OpModeManager;
import com.qualcomm.robotcore.eventloop.opmode.OpModeRegistrar;

import org.firstinspires.ftc.ftccommon.external.OnCreate;
import org.firstinspires.ftc.robotcore.internal.opmode.OpModeMeta;
import org.firstinspires.ftc.teamcode.util.MicroSDSearcher;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public final class GeneratedAutoEntrypoints {
    private static final ArrayList<String> assetAutos = new ArrayList<>();

    @OnCreate
    public static void start(Context context) {
        AssetManager assetManager = context.getAssets();
        try {
            String[] autoFileNames = assetManager.list("");
            if (autoFileNames == null) return;
            for (String autoFileName : autoFileNames) {
                File autoFile = new File(autoFileName);
                if (!autoFile.exists()) continue;
                if (autoFile.isDirectory()) continue;
                assetAutos.add(autoFileName);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @OpModeRegistrar
    public static void registerMicroSDAutos(OpModeManager opModeManager) {
        String autoSDPath = MicroSDSearcher.findMicroSD();
        if (autoSDPath == null) return;

        File autoSD = new File(autoSDPath);
        if (!autoSD.exists()) return;
        if (!autoSD.isDirectory()) return;

        File autoDirectory = new File(autoSDPath + "/autos");
        if (!autoDirectory.exists()) return;
        if (!autoDirectory.isDirectory()) return;

        File[] autoFiles = autoDirectory.listFiles();
        if (autoFiles == null) return;

        for (File autoFile : autoFiles) {
            if (autoFile.isDirectory()) continue;
            OpModeMeta meta = new OpModeMeta.Builder()
                    .setName(autoFile.getName())
                    .setGroup("MicroSD Autonomous")
                    .setFlavor(OpModeMeta.Flavor.AUTONOMOUS)
                    .build();
            opModeManager.register(meta, new GenericAutoEntrypoint(autoFile.getAbsolutePath(), false));
        }
    }

    @OpModeRegistrar
    public static void registerAssetAutos(OpModeManager opModeManager) {
        for (String autoFileName : assetAutos) {
            OpModeMeta meta = new OpModeMeta.Builder()
                    .setName("[Internal] " + autoFileName)
                    .setGroup("Internal Autonomous")
                    .setFlavor(OpModeMeta.Flavor.AUTONOMOUS)
                    .build();
            opModeManager.register(meta, new GenericAutoEntrypoint(autoFileName, true));
        }
    }
}
