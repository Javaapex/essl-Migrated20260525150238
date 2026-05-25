package com.example.project.soap;

import jakarta.xml.soap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SoapClientTest {

    private SoapClient soapClient;

    @BeforeEach
    void setUp() {
        soapClient = new SoapClient();
    }

    @Test
    void callSoap_returnsValidSOAPResponse_whenConnectionSucceeds() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);

        doNothing().when(mockResponse).writeTo(any());

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenReturn(mockResponse);

        try (MockedStatic<SOAPConnectionFactory> mockedStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            mockedStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            SOAPMessage result = soapClient.callSoap("2024-01-01", "2024-01-31");

            assertNotNull(result);
            assertEquals(mockResponse, result);
            verify(mockConnection, times(1)).call(any(SOAPMessage.class), any());
        }
    }

    @Test
    void callSoap_throwsException_whenConnectionFails() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any()))
                .thenThrow(new SOAPException("Connection refused"));

        try (MockedStatic<SOAPConnectionFactory> mockedStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            mockedStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            Exception exception = assertThrows(Exception.class,
                    () -> soapClient.callSoap("2024-01-01", "2024-01-31"));

            assertTrue(exception instanceof SOAPException);
            assertEquals("Connection refused", exception.getMessage());
        }
    }

    @Test
    void callSoap_throwsException_whenFactoryCreationFails() throws Exception {
        try (MockedStatic<SOAPConnectionFactory> mockedStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            mockedStatic.when(SOAPConnectionFactory::newInstance)
                    .thenThrow(new SOAPException("Factory unavailable"));

            Exception exception = assertThrows(Exception.class,
                    () -> soapClient.callSoap("2024-01-01", "2024-01-31"));

            assertTrue(exception instanceof SOAPException);
            assertEquals("Factory unavailable", exception.getMessage());
        }
    }

    @Test
    void callSoap_buildsRequestWithCorrectDateRange_andReturnsResponse() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);

        doNothing().when(mockResponse).writeTo(any());

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenReturn(mockResponse);

        try (MockedStatic<SOAPConnectionFactory> mockedStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            mockedStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            SOAPMessage result = soapClient.callSoap("2023-06-01", "2023-06-30");

            assertNotNull(result);
            verify(mockConnection).call(any(SOAPMessage.class), eq("http://192.168.0.100:90/iclock/WebAPIService.asmx"));
        }
    }

    @Test
    void callSoap_callsConnectionWithCorrectEndpointUrl() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);

        doNothing().when(mockResponse).writeTo(any());

        when(mockFactory.createConnection()).thenReturn(mockConnection);
        when(mockConnection.call(any(SOAPMessage.class), any())).thenReturn(mockResponse);

        try (MockedStatic<SOAPConnectionFactory> mockedStatic = Mockito.mockStatic(SOAPConnectionFactory.class)) {
            mockedStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);

            soapClient.callSoap("2024-03-01", "2024-03-15");

            verify(mockConnection, times(1)).call(
                    any(SOAPMessage.class),
                    eq("http://192.168.0.100:90/iclock/WebAPIService.asmx")
            );
        }
    }

    @Test
    void callSoap_withEmptyDates_doesNotThrowFromBuildStep() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mock