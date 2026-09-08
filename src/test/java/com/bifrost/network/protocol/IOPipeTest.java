package com.bifrost.network.protocol;

import org.junit.jupiter.api.Test;

import com.bifrost.dto.Command;
import com.bifrost.dto.Request;
import com.bifrost.dto.Response;
import com.bifrost.network.connection.Connection;
import com.bifrost.network.connection.TCPConnection;
import com.bifrost.network.protocol.IOPipe;
import com.bifrost.network.protocol.Protocol;
import com.bifrost.dto.Status;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;



public class IOPipeTest {
    private Protocol testPipe;

    @BeforeEach
    void setup() {
        testPipe = new IOPipe();
    }

    

    @Test
    void testValidCommands() throws Exception {
        String rawBytes = "PUT name John\n";
        Request expectedRequest = new Request(Command.PUT, List.of("name", "John"));

        Connection conn = new testConnection(rawBytes);
        Request actualRequest = testPipe.parse(conn);

        assertEquals(expectedRequest.command, actualRequest.command);
        assertEquals(expectedRequest.args, actualRequest.args);

    }

    @Test
    void testInvalidCommand() throws Exception {
        String rawBytes = "INVALID name John\n";

        Connection conn = new testConnection(rawBytes);

        Request actualRequest = testPipe.parse(conn);

        assertNull(actualRequest);
    }

    @Test
    void testSerializeOk() throws Exception{
        
        Response response = new Response(Status.OK, "value1");
        String expectedSerializedResponse = "OK:value1";

        String actualSerializedResponse = testPipe.serialize(response);

        assertEquals(expectedSerializedResponse, actualSerializedResponse);
    }

    @Test 
    void testValuedSerializeError() throws Exception{
        Response response = new Response(Status.ERROR, null);
        String expectedSerializedResponse = "ERROR";

        String actualSerializedResponse = testPipe.serialize(response);

        assertEquals(expectedSerializedResponse, actualSerializedResponse);
    }

    @Test 
    void testNullValueSerialize() throws Exception{
        Response response = new Response(Status.OK, null);
        String expectedSerializedResponse = "OK";

        String actualSerializedResponse = testPipe.serialize(response);

        assertEquals(expectedSerializedResponse, actualSerializedResponse);
    }

    @Test 
    void testSpaceInCommand() throws Exception{
        String rawBytes = "PUT name John Doe\n";
        Request expectedRequest = new Request(Command.PUT, List.of("name", "John"));

        Connection conn = new testConnection(rawBytes);
        Request actualRequest = testPipe.parse(conn);

        assertEquals(expectedRequest.command, actualRequest.command);
        assertEquals(expectedRequest.args, actualRequest.args);
    }

    @Test 
    void testEmptyRequest() throws Exception{
        String rawBytes = "\n";

        Connection conn = new testConnection(rawBytes);

        Request actualRequest = testPipe.parse(conn);

        assertNull(actualRequest);
    }

    @Test 
    void testCommandWithNoArgs() throws Exception{
        String rawBytes = "GET\n";

        Connection conn = new testConnection(rawBytes);
        Request actualRequest = testPipe.parse(conn);

        assertNull(actualRequest);
        

    }
}
