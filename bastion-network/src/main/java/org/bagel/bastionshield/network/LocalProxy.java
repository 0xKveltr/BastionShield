package org.bagel.bastionshield.network;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.concurrent.*;

public final class LocalProxy {
    private static final int MAX_HANDSHAKE = 2048;
    private final Semaphore slots = new Semaphore(32);
    private final Path grant = Path.of(System.getProperty("user.home"), ".bastion-local-verify");
    private final Object grantLock = new Object();

    public void run() throws IOException {
        Files.deleteIfExists(grant);
        try (var workers = Executors.newVirtualThreadPerTaskExecutor();
             var listener = new ServerSocket()) {
            listener.bind(new InetSocketAddress("127.0.0.1", 25565));
            System.out.println("Local test proxy: 127.0.0.1:25565");
            while (!Thread.currentThread().isInterrupted()) {
                Socket client = listener.accept();
                if (!slots.tryAcquire()) { client.close(); continue; }
                workers.submit(() -> {
                    try (client) { relay(client); }
                    catch (IOException ignored) { }
                    finally { slots.release(); }
                });
            }
        }
    }

    private boolean consumeGrant() throws IOException {
        synchronized (grantLock) {
            if (!Files.exists(grant)) return false;
            long age = System.currentTimeMillis() - Files.getLastModifiedTime(grant).toMillis();
            Files.deleteIfExists(grant);
            return age >= 0 && age <= 15000;
        }
    }

    private void relay(Socket client) throws IOException {
        client.setSoTimeout(5000);
        InputStream input = client.getInputStream();
        int length = readVarInt(input);
        if (length <= 0 || length > MAX_HANDSHAKE) return;
        byte[] frame = input.readNBytes(length);
        if (frame.length != length) return;
        var data = new ByteArrayInputStream(frame);
        if (readVarInt(data) != 0) return;
        readVarInt(data); // protocol
        int hostLength = readVarInt(data);
        if (hostLength < 1 || hostLength > 1020 || hostLength > data.available() - 3) return;
        data.skipNBytes(hostLength);
        if (data.read() < 0 || data.read() < 0) return;
        int intention = readVarInt(data);
        if (data.available() != 0 || intention < 1 || intention > 3) return;
        if (intention == 3 && !consumeGrant()) return;
        int port = intention == 3 ? 25567 : 25566;
        try (var backend = new Socket()) {
            backend.connect(new InetSocketAddress("127.0.0.1", port), 3000);
            client.setSoTimeout(0);
            client.setTcpNoDelay(true);
            backend.setTcpNoDelay(true);
            writeVarInt(backend.getOutputStream(), length);
            backend.getOutputStream().write(frame);
            backend.getOutputStream().flush();
            Thread upstream = Thread.startVirtualThread(() -> pump(client, backend));
            try { pump(backend, client); }
            finally {
                close(client);
                close(backend);
                try { upstream.join(); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }

    private static void pump(Socket source, Socket target) {
        try { source.getInputStream().transferTo(target.getOutputStream()); }
        catch (IOException ignored) { }
        finally { close(source); close(target); }
    }

    private static void close(Socket socket) {
        try { socket.close(); } catch (IOException ignored) { }
    }

    static int readVarInt(InputStream in) throws IOException {
        int value = 0;
        for (int i = 0; i < 5; i++) {
            int b = in.read();
            if (b < 0) throw new EOFException();
            if (i == 4 && (b & 0xf0) != 0) throw new IOException("Invalid VarInt");
            value |= (b & 127) << (7 * i);
            if ((b & 128) == 0) return value;
        }
        throw new IOException("VarInt too long");
    }

    static void writeVarInt(OutputStream out, int value) throws IOException {
        while ((value & ~127) != 0) {
            out.write((value & 127) | 128);
            value >>>= 7;
        }
        out.write(value);
    }
}
