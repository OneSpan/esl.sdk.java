package com.silanis.esl.sdk.examples;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

import static com.silanis.esl.sdk.PackageStatus.COMPLETED;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Created by whou on 08/12/14.
 */
public class ProxyConfigurationExampleTest {

    @Test
    public void verifyResult() throws IOException {
        ProxyConfigurationExample example = new ProxyConfigurationExample();

        // In a real deployment the proxies are provided by the customer; here we start local ones for the test.
        try (HttpProxyServer ignored = new HttpProxyServer(example.proxyPort, null, null);
             HttpProxyServer ignoredToo = new HttpProxyServer(example.proxyWithCredentialsPort, example.proxyUserName, example.proxyPassword)) {
            example.run();
        }

        assertThat(example.retrievedPackage1, notNullValue());
        assertThat(example.retrievedPackage1.getStatus(), is(COMPLETED));
        assertThat(example.retrievedPackage2, notNullValue());
        assertThat(example.retrievedPackage2.getStatus(), is(COMPLETED));
    }

    /**
     * Minimal local forward HTTP proxy built on the JDK only: supports HTTPS tunneling (CONNECT), plain HTTP
     * requests in absolute-URI form and optional Basic proxy authentication. Listens on the loopback interface only.
     */
    private static final class HttpProxyServer implements Closeable {

        private final ServerSocket serverSocket;
        private final String expectedProxyAuthorization;
        private final Set<Socket> openSockets = ConcurrentHashMap.newKeySet();
        private final ExecutorService executor = Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, "test-http-proxy");
            thread.setDaemon(true);
            return thread;
        });
        private volatile boolean stopped;

        HttpProxyServer(int port, String userName, String password) throws IOException {
            expectedProxyAuthorization = userName == null ? null
                    : "Basic " + Base64.getEncoder().encodeToString((userName + ":" + password).getBytes(StandardCharsets.UTF_8));
            serverSocket = new ServerSocket();
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), port));
            executor.execute(this::acceptConnections);
        }

        @Override
        public void close() {
            stopped = true;
            closeQuietly(serverSocket);
            closeOpenSockets();
            executor.shutdownNow();
            try {
                // Closing the sockets unblocks the worker threads; wait (bounded) for them to finish.
                executor.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            // Sweep again in case a socket was registered while the first pass was running.
            closeOpenSockets();
        }

        private void closeOpenSockets() {
            for (Socket socket : openSockets) {
                closeQuietly(socket);
            }
        }

        private void acceptConnections() {
            while (!stopped) {
                Socket client;
                try {
                    client = track(serverSocket.accept());
                } catch (IOException e) {
                    return;
                }
                // A connection accepted while close() is running must not outlive the proxy.
                if (stopped) {
                    closeQuietly(client);
                    return;
                }
                try {
                    executor.execute(() -> handle(client));
                } catch (RejectedExecutionException e) {
                    closeQuietly(client);
                    return;
                }
            }
        }

        private void handle(Socket client) {
            Socket upstream = null;
            try {
                InputStream clientIn = client.getInputStream();
                OutputStream clientOut = client.getOutputStream();
                String head = readHead(clientIn);
                String[] lines = head.split("\r\n");
                String[] requestLine = lines[0].split(" ");
                if (requestLine.length != 3) {
                    respond(clientOut, "400 Bad Request", "");
                    return;
                }
                if (expectedProxyAuthorization != null && !expectedProxyAuthorization.equals(header(lines, "Proxy-Authorization"))) {
                    respond(clientOut, "407 Proxy Authentication Required", "Proxy-Authenticate: Basic realm=\"proxy\"\r\n");
                    return;
                }
                if ("CONNECT".equalsIgnoreCase(requestLine[0])) {
                    String[] hostAndPort = requestLine[1].split(":");
                    upstream = track(new Socket(hostAndPort[0], hostAndPort.length > 1 ? Integer.parseInt(hostAndPort[1]) : 443));
                    clientOut.write("HTTP/1.1 200 Connection established\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
                    clientOut.flush();
                } else {
                    URI uri = URI.create(requestLine[1]);
                    upstream = track(new Socket(uri.getHost(), uri.getPort() == -1 ? 80 : uri.getPort()));
                    // Origin servers accept absolute-form request targets, so the request head is forwarded as is.
                    upstream.getOutputStream().write(head.getBytes(StandardCharsets.ISO_8859_1));
                }
                relay(client, clientIn, upstream);
            } catch (Exception e) {
                // connection reset or proxy stopped
            } finally {
                closeQuietly(upstream);
                closeQuietly(client);
            }
        }

        private void relay(Socket client, InputStream clientIn, Socket upstream) throws Exception {
            Future<?> downstream = executor.submit(() -> {
                try {
                    copy(upstream.getInputStream(), client.getOutputStream());
                    client.shutdownOutput();
                } catch (IOException e) {
                    closeQuietly(client);
                }
            });
            try {
                copy(clientIn, upstream.getOutputStream());
                upstream.shutdownOutput();
            } catch (IOException e) {
                closeQuietly(upstream);
            }
            downstream.get();
        }

        /** Reads the request line and headers, up to and including the empty line, one byte at a time. */
        private static String readHead(InputStream in) throws IOException {
            ByteArrayOutputStream head = new ByteArrayOutputStream();
            int b;
            while ((b = in.read()) != -1 && head.size() < 64 * 1024) {
                head.write(b);
                if (b == '\n' && head.toString("ISO-8859-1").endsWith("\r\n\r\n")) {
                    return head.toString("ISO-8859-1");
                }
            }
            throw new IOException("Incomplete request head");
        }

        private static String header(String[] lines, String name) {
            for (String line : lines) {
                int colon = line.indexOf(':');
                if (colon > 0 && line.substring(0, colon).trim().equalsIgnoreCase(name)) {
                    return line.substring(colon + 1).trim();
                }
            }
            return null;
        }

        private static void respond(OutputStream out, String status, String extraHeaders) throws IOException {
            String response = "HTTP/1.1 " + status + "\r\n" + extraHeaders + "Content-Length: 0\r\nConnection: close\r\n\r\n";
            out.write(response.getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
        }

        private static void copy(InputStream in, OutputStream out) throws IOException {
            byte[] buffer = new byte[16 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
                out.flush();
            }
        }

        private Socket track(Socket socket) {
            openSockets.add(socket);
            return socket;
        }

        private void closeQuietly(Closeable closeable) {
            if (closeable == null) {
                return;
            }
            openSockets.remove(closeable);
            try {
                closeable.close();
            } catch (IOException ignored) {
                // ignore
            }
        }
    }
}
