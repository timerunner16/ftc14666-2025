package org.firstinspires.ftc.teamcode.entrypoints;

import com.qualcomm.robotcore.eventloop.opmode.OpModeManager;
import com.qualcomm.robotcore.eventloop.opmode.OpModeRegistrar;

import org.firstinspires.ftc.robotcore.internal.opmode.OpModeMeta;
import org.firstinspires.ftc.teamcode.util.MicroSDSearcher;

import java.io.File;

public final class GeneratedAutoEntrypoints {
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
        // not sure how to implement this from an @OpModeRegistrar - cant find a way to get Context for getting AssetManager since there's no HardwareMap
    }
}
