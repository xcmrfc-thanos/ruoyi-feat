package com.ruoyi.framework.satoken;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * 最小化认证 Redis (RESP2) 客户端，弥补 Redisun 1.4.0 不发送 AUTH 的缺陷。
 *
 * <p>Redisun 1.4.0 的 {@code RedisunOptions.setPassword} 被存储但连接建立时从不发送 AUTH，
 * 无法连接开启 requirepass 的 Redis。本类用原生 RESP2 协议实现 Sa-Token 所需的
 * GET/SET/DEL/EXPIRE/TTL，连接建立后先 AUTH 再 SELECT。</p>
 *
 * <p>同步单连接 + 失败重连，满足联调期单实例需求；非线程池化，高并发场景需改造。</p>
 */
public class FeatRedisClient {

    private final String host;
    private final int port;
    private final String password;
    private final int database;

    private Socket socket;
    private InputStream in;
    private OutputStream out;

    public FeatRedisClient() {
        String addr = System.getenv("FEAT_REDIS_ADDRESS");
        if (addr == null || addr.isEmpty()) {
            addr = "127.0.0.1:6379";
        }
        String[] hp = addr.split(":");
        this.host = hp[0].trim();
        this.port = Integer.parseInt(hp[1].trim());
        this.password = System.getenv("FEAT_REDIS_PASSWORD");
        this.database = 0;
    }

    private synchronized void ensureConnected() throws IOException {
        if (socket != null && !socket.isClosed() && socket.isConnected()) {
            return;
        }
        closeQuietly();
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 5000);
        socket.setSoTimeout(10000);
        socket.setKeepAlive(true);
        in = socket.getInputStream();
        out = socket.getOutputStream();
        if (password != null && !password.isEmpty()) {
            Object auth = send(false, "AUTH", password);
            if (auth instanceof Exception) {
                throw new IOException("Redis AUTH failed: " + auth);
            }
        }
        if (database != 0) {
            send(false, "SELECT", String.valueOf(database));
        }
    }

    /** 发送命令并解析响应；失败时重连重试一次。 */
    public synchronized Object send(String... parts) throws IOException {
        try {
            ensureConnected();
            return send(false, parts);
        } catch (IOException e) {
            closeQuietly();
            ensureConnected();
            return send(false, parts);
        }
    }

    private Object send(boolean retry, String... parts) throws IOException {
        writeCommand(parts);
        return readResponse();
    }

    private void writeCommand(String[] parts) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('*').append(parts.length).append("\r\n");
        for (String p : parts) {
            byte[] b = p.getBytes(StandardCharsets.UTF_8);
            sb.append('$').append(b.length).append("\r\n");
            out.write(sb.toString().getBytes(StandardCharsets.US_ASCII));
            out.write(b);
            out.write('\r');
            out.write('\n');
            sb.setLength(0);
        }
        out.flush();
    }

    private Object readResponse() throws IOException {
        int c = in.read();
        if (c < 0) {
            throw new IOException("Redis connection closed (EOF)");
        }
        switch (c) {
            case '+':
                return readLine();
            case '-':
                String err = readLine();
                return new IOException("Redis error: " + err);
            case ':':
                return Long.parseLong(readLine());
            case '$':
                long len = Long.parseLong(readLine());
                if (len < 0) {
                    return null;
                }
                byte[] data = new byte[(int) len];
                readFully(data);
                readCrlf();
                return new String(data, StandardCharsets.UTF_8);
            case '*':
                long count = Long.parseLong(readLine());
                if (count < 0) {
                    return null;
                }
                Object[] arr = new Object[(int) count];
                for (int i = 0; i < count; i++) {
                    arr[i] = readResponse();
                }
                return arr;
            default:
                throw new IOException("Unexpected RESP byte: " + (char) c);
        }
    }

    private String readLine() throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) >= 0) {
            if (c == '\r') {
                in.read();
                break;
            }
            sb.append((char) c);
        }
        return sb.toString();
    }

    private void readFully(byte[] buf) throws IOException {
        int off = 0;
        while (off < buf.length) {
            int n = in.read(buf, off, buf.length - off);
            if (n < 0) {
                throw new IOException("Redis EOF reading bulk");
            }
            off += n;
        }
    }

    private void readCrlf() throws IOException {
        in.read();
        in.read();
    }

    private void closeQuietly() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
        } finally {
            socket = null;
            in = null;
            out = null;
        }
    }

    public synchronized void close() {
        closeQuietly();
    }
}
