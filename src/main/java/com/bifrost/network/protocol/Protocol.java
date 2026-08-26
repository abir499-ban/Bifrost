package com.bifrost.network.protocol;

import com.bifrost.dto.*;
import com.bifrost.network.connection.Connection;
import java.io.IOException;

public interface Protocol{
    Request parse(Connection conn) throws IOException;
    String serialize(Response response) throws IOException;
}
