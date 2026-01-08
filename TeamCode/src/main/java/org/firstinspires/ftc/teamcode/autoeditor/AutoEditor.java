package org.firstinspires.ftc.teamcode.autoeditor;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;

import com.acmerobotics.dashboard.DashboardCore;
import com.acmerobotics.dashboard.Mutex;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpModeManager;
import com.qualcomm.robotcore.eventloop.opmode.OpModeRegistrar;
import com.qualcomm.robotcore.util.WebHandlerManager;
import com.qualcomm.robotcore.util.WebServer;

import org.firstinspires.ftc.ftccommon.external.OnCreate;
import org.firstinspires.ftc.ftccommon.external.OnDestroy;
import org.firstinspires.ftc.ftccommon.external.WebHandlerRegistrar;
import org.firstinspires.ftc.robotcore.internal.opmode.OpModeMeta;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.robotcore.internal.webserver.WebHandler;
import org.firstinspires.ftc.robotserver.internal.webserver.MimeTypesUtil;
import org.firstinspires.ftc.teamcode.util.MicroSDSearcher;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import fi.iki.elonen.NanoHTTPD;
import fi.iki.elonen.NanoWSD;

/**
 * AutoEditor web server based on FTC-Dashboard (and using some of its resources)
 */
public class AutoEditor {
    public static AutoEditor instance;

    private final NanoWSD server = new NanoWSD(1100) {
        @Override
        protected WebSocket openWebSocket(IHTTPSession handshake) {
            return new AutoEditorWS(handshake);
        }
    };

    private final Mutex<List<SendFun>> sockets = new Mutex<>(new ArrayList<>());

    public enum MessageType {
        GET_AVAILABLE_AUTOS(GetAvailableAutos.class),
        RECEIVE_AVAILABLE_AUTOS(ReceiveAvailableAutos.class),
        GET_AUTO_PATH(GetAutoPath.class),
        RECEIVE_AUTO_PATH(ReceiveAutoPath.class),
        SAVE_AUTO_PATH(SaveAutoPath.class);

        final Class<? extends Message> msgClass;

        MessageType(Class<? extends Message> msgClass) {
            this.msgClass = msgClass;
        }
    }

    public static class Message {
        private final MessageType m_type;

        public Message(MessageType type) {
            m_type = type;
        }

        public MessageType getType() {
            return m_type;
        }
    }

    public static class GetAvailableAutos extends Message {
        public GetAvailableAutos() {
            super(MessageType.GET_AVAILABLE_AUTOS);
        }
    }

    public static class ReceiveAvailableAutos extends Message {
        private final String[] m_autos;

        public ReceiveAvailableAutos(String[] autos) {
            super(MessageType.RECEIVE_AVAILABLE_AUTOS);
            m_autos = autos;
        }

        public String[] getAutos() {
            return m_autos;
        }
    }

    public static class GetAutoPath extends Message {
        private final String m_path;

        public GetAutoPath(String path) {
            super(MessageType.GET_AUTO_PATH);
            m_path = path;
        }

        public String getPath() {
            return m_path;
        }
    }

    public static class ReceiveAutoPath extends Message {
        private final String m_data;

        public ReceiveAutoPath(String data) {
            super(MessageType.RECEIVE_AUTO_PATH);
            m_data = data;
        }

        public String getData() {
            return m_data;
        }
    }

    public static class SaveAutoPath extends Message {
        private final String m_path;
        private final String m_data;

        public SaveAutoPath(String path, String data) {
            super(MessageType.SAVE_AUTO_PATH);
            m_path = path;
            m_data = data;
        }

        public String getPath() {
            return m_path;
        }

        public String getData() {
            return m_data;
        }
    }

    public interface SendFun {
        void send(Message message);
    }

    public interface SocketHandler {
        void onOpen();
        void onClose();
        boolean onMessage(Message message);
    }

    private SocketHandler newSocket(final SendFun sendFun) {
        return new SocketHandler() {
            @Override
            public void onOpen() {
                sockets.with(l -> {
                    l.add(sendFun);
                });
            }

            @Override
            public void onClose() {
                sockets.with(l -> {
                    l.remove(sendFun);
                });
            }

            @Override
            public boolean onMessage(Message message) {
                return false;
            }
        };
    }

    public class AutoEditorWS extends NanoWSD.WebSocket implements SendFun {
        final SocketHandler socketHandler = newSocket(this);

        public AutoEditorWS(NanoHTTPD.IHTTPSession handshakeRequest) {
            super(handshakeRequest);
        }

        @Override
        public void send(Message message) {
            try {
                String messageStr = DashboardCore.GSON.toJson(message);
                send(messageStr);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        protected void onOpen() {
            socketHandler.onOpen();
        }

        @Override
        protected void onClose(NanoWSD.WebSocketFrame.CloseCode code, String reason, boolean byRemote) {
            socketHandler.onClose();
        }

        @Override
        protected void onMessage(NanoWSD.WebSocketFrame message) {
            String payload = message.getTextPayload();
            Message msg = DashboardCore.GSON.fromJson(payload, Message.class);

            if (socketHandler.onMessage(msg)) return;

            switch (msg.getType()) {
                case GET_AVAILABLE_AUTOS: {
                    String autoSDPath = MicroSDSearcher.findMicroSD();
                    if (autoSDPath == null) return;

                    File autos = new File(autoSDPath + "/autos");
                    if (!autos.exists()) return;
                    if (!autos.isDirectory()) return;

                    send(new ReceiveAvailableAutos(autos.list()));
                    break;
                }
                case GET_AUTO_PATH: {
                    GetAutoPath gap = (GetAutoPath)msg;
                    File file = new File(gap.getPath());
                    if (!file.exists()) return;
                    if (!file.isFile()) return;
                    if (!file.canRead()) return;

                    String output;
                    try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
                        StringBuilder stringBuilder = new StringBuilder();
                        String line = bufferedReader.readLine();

                        while (line != null) {
                            stringBuilder.append(line);
                            stringBuilder.append(System.lineSeparator());
                            line = bufferedReader.readLine();
                        }
                        output = stringBuilder.toString();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                    send(new ReceiveAutoPath(output));
                    break;
                }
                case SAVE_AUTO_PATH: {
                    SaveAutoPath sap = (SaveAutoPath)msg;
                    if (sap.getPath() == null) return;
                    if (sap.getData() == null) return;

                    File file = new File(sap.getPath());
                    if (!file.exists()) return;
                    if (!file.isFile()) return;
                    if (!file.canWrite()) return;

                    try (FileWriter fileWriter = new FileWriter(file, false)) {
                        fileWriter.write(sap.getData());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    break;
                }
                default: {
                    System.out.println("Received unknown message of type " + msg.getType());
                    System.out.println(msg);
                    break;
                }
            }
        }

        @Override
        protected void onPong(NanoWSD.WebSocketFrame pong) {}

        @Override
        protected void onException(IOException exception) {}
    }

    @OnCreate
    public static void start(Context context) {
        Activity activity = AppUtil.getInstance().getActivity();
        if (activity == null) return;
        SharedPreferences pref = activity.getSharedPreferences("AutoEditor", Context.MODE_PRIVATE);
        boolean enabled = pref.getBoolean("Enabled", true);
        if (enabled && instance == null) instance = new AutoEditor();
    }

    @OnDestroy
    public static void stop(Context context) {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }

    private void close() {
        server.stop();
    }

    public static void enable() {
        Activity activity = AppUtil.getInstance().getActivity();
        if (activity == null) return;
        SharedPreferences pref = activity.getSharedPreferences("AutoEditor", Context.MODE_PRIVATE);
        pref.edit().putBoolean("Enabled", true).apply();
        if (instance == null) start(activity.getBaseContext());
    }

    public static void disable() {
        Activity activity = AppUtil.getInstance().getActivity();
        if (activity == null) return;
        SharedPreferences pref = activity.getSharedPreferences("AutoEditor", Context.MODE_PRIVATE);
        pref.edit().putBoolean("Enabled", false).apply();
        if (instance != null) stop(activity.getBaseContext());
    }

    public static void toggle() {
        Activity activity = AppUtil.getInstance().getActivity();
        if (activity == null) return;
        SharedPreferences pref = activity.getSharedPreferences("AutoEditor", Context.MODE_PRIVATE);
        boolean enabled = pref.getBoolean("Enabled", true);
        if (enabled) disable();
        else enable();
    }

    @OpModeRegistrar
    public static void registerOpMode(OpModeManager opModeManager) {
        OpModeMeta meta = new OpModeMeta.Builder()
                .setName("Enable/Disable Editor")
                .setGroup("Auto Editor")
                .setFlavor(OpModeMeta.Flavor.AUTONOMOUS)
                .build();
        OpMode opMode = new LinearOpMode() {
            @Override
            public void runOpMode() throws InterruptedException {
                waitForStart();
                toggle();
            }
        };
        opModeManager.register(meta, opMode);
    }

    public static AutoEditor getInstance() {
        return instance;
    }

    @WebHandlerRegistrar
    public static void attachWebHandler(Context context, WebHandlerManager manager) {
        if (instance != null) instance.handleWebServer(manager);
    }

    private void handleWebServer(WebHandlerManager webHandlerManager) {
        WebServer webServer = webHandlerManager.getWebServer();
        if (webServer == null) {
            return;
        }

        Activity activity = AppUtil.getInstance().getActivity();
        if (activity == null) return;
        AssetManager assetManager = activity.getAssets();

        webHandlerManager.register("/autoeditor", newStaticAssetHandler(assetManager, "autoeditor/index.html"));
        webHandlerManager.register("/autoeditor/", newStaticAssetHandler(assetManager, "autoeditor/index.html"));

        addAssetWebHandlers(webHandlerManager, assetManager, "autoeditor");
    }

    private WebHandler newStaticAssetHandler(final AssetManager assetManager, final String file) {
        return session -> {
            if (session.getMethod() == NanoHTTPD.Method.GET) {
                String mimeType = MimeTypesUtil.determineMimeType(file);
                return NanoHTTPD.newChunkedResponse(NanoHTTPD.Response.Status.OK,
                        mimeType, assetManager.open(file));
            } else {
                return NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND,
                        NanoHTTPD.MIME_PLAINTEXT, "");
            }
        };
    }

    private void addAssetWebHandlers(WebHandlerManager webHandlerManager,
                                     AssetManager assetManager, String path) {
        try {
            String[] fileNames = assetManager.list(path);
            if (fileNames == null) return;

            if (fileNames.length > 0) {
                for (String fileName : fileNames) {
                    addAssetWebHandlers(webHandlerManager, assetManager, path + "/" + fileName);
                }
            } else {
                webHandlerManager.register("/" + path, newStaticAssetHandler(assetManager, path));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
