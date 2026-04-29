package com.ylsdev.library.core;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import java.io.IOException;
import java.net.URI;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CountDownLatch;

public class Main {
    public static final String BASE_URI = "http://0.0.0.0:1337/";
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);

    public static HttpServer startServer() {
        final JerseyApplication rc = new JerseyApplication();
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);

    }

    public static void main(String[] args) throws IOException, InterruptedException {

        final HttpServer server = startServer();
        System.out.println(String.format("Jersey app started with endpoints available at %s", BASE_URI));

        CountDownLatch latch = new CountDownLatch(1);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdownNow();
            latch.countDown();
        }));

        latch.await(); // HACK: there's no other way to keep it up on docker
    }
}