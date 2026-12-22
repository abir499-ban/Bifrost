package com.bifrostclient;

import java.util.ResourceBundle;

public class CLIConfig {
    private static final ResourceBundle config = ResourceBundle.getBundle("application");

    private static final int port = Integer.parseInt(config.getString("server.port"));
    private static final String host = config.getString("client.host");
    private static final String serverName = config.getString("server.name");

    public static int getPort() {
        return port;
    }

    public static String getHost() {
        return host;
    }

    public static String getServerName() {
        return serverName;
    }
}
