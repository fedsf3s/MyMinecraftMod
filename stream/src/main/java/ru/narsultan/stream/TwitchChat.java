package ru.narsultan.stream;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

final class TwitchChat implements WebSocket.Listener {
    private final StreamConfig config;
    private final Consumer<String> onCommand;
    private volatile WebSocket socket;
    TwitchChat(StreamConfig config, Consumer<String> onCommand) { this.config = config; this.onCommand = onCommand; }
    void connect() {
        HttpClient.newHttpClient().newWebSocketBuilder().buildAsync(URI.create("wss://irc-ws.chat.twitch.tv:443"), this)
            .thenAccept(ws -> socket = ws).exceptionally(error -> { System.err.println("[NAR SULTAN STREAM] Twitch connection failed: " + error.getMessage()); return null; });
    }
    boolean isConnected() { return socket != null && !socket.isOutputClosed(); }
    @Override public void onOpen(WebSocket ws) {
        socket = ws; ws.sendText("PASS " + config.oauth + "\r\n", true);
        ws.sendText("NICK " + config.channel.toLowerCase() + "\r\n", true);
        ws.sendText("JOIN #" + config.channel.toLowerCase() + "\r\n", true);
        ws.request(1);
    }
    @Override public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
        String line = data.toString();
        if (line.startsWith("PING")) ws.sendText("PONG :tmi.twitch.tv\r\n", true);
        int marker = line.indexOf(" PRIVMSG #");
        if (marker >= 0) {
            int body = line.indexOf(" :", marker);
            if (body >= 0) onCommand.accept(line.substring(body + 2).trim());
        }
        ws.request(1); return null;
    }
    @Override public void onError(WebSocket ws, Throwable error) { System.err.println("[NAR SULTAN STREAM] Twitch error: " + error.getMessage()); }
    void close() { if (socket != null) socket.sendClose(WebSocket.NORMAL_CLOSURE, "server stopping"); }
}
