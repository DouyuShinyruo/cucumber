package io.github.shinyruo.hellocucumber.web;

import io.javalin.http.Context;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class AllureServiceSecurityTest {

    private AllureService allureService;
    private Context mockContext;

    @BeforeMethod
    public void setUp() {
        allureService = new AllureService();
        mockContext = mock(Context.class);
    }

    @Test
    public void testPathTraversalBlocked() {
        // Test various path traversal attempts
        String[] maliciousPaths = {
            "../../../etc/passwd",
            "..\\..\\..\\windows\\system32",
            "./../../secret.json",
            "/etc/passwd",
            "subdir/../../allure-results.json"
        };

        for (String maliciousPath : maliciousPaths) {
            reset(mockContext);
            when(mockContext.pathParam("filename")).thenReturn(maliciousPath);
            when(mockContext.status(anyInt())).thenReturn(mockContext);

            allureService.getResultFile(mockContext);

            // Should return 400 status
            verify(mockContext).status(400);
            verify(mockContext).result("Invalid filename");
        }
    }

    @Test
    public void testNullByteBlocked() {
        // Test null byte injection
        when(mockContext.pathParam("filename")).thenReturn("test.json\u0000.txt");
        when(mockContext.status(anyInt())).thenReturn(mockContext);

        allureService.getResultFile(mockContext);

        // Should return 400 status
        verify(mockContext).status(400);
        verify(mockContext).result("Invalid filename");
    }

    @Test
    public void testNonJsonBlocked() {
        // Test non-.json files are rejected
        String[] nonJsonFiles = {
            "test.txt",
            "report.html",
            "script.js",
            "style.css",
            "data.xml",
            "config.yaml"
        };

        for (String nonJsonFile : nonJsonFiles) {
            reset(mockContext);
            when(mockContext.pathParam("filename")).thenReturn(nonJsonFile);
            when(mockContext.status(anyInt())).thenReturn(mockContext);

            allureService.getResultFile(mockContext);

            // Should return 400 status
            verify(mockContext).status(400);
            verify(mockContext).result("Invalid filename");
        }
    }

    @Test
    public void testValidJsonFileAccepted() {
        // Test valid .json file name is accepted
        when(mockContext.pathParam("filename")).thenReturn("valid-result.json");
        when(mockContext.status(anyInt())).thenReturn(mockContext);

        allureService.getResultFile(mockContext);

        // Should NOT return 400 (file may not exist, but path is valid)
        verify(mockContext, never()).status(400);
        // Since file doesn't exist, should return 404
        verify(mockContext).status(404);
    }

    @Test
    public void testEmptyFilenameRejected() {
        when(mockContext.pathParam("filename")).thenReturn("");
        when(mockContext.status(anyInt())).thenReturn(mockContext);

        allureService.getResultFile(mockContext);

        // Should return 400 (doesn't end with .json)
        verify(mockContext).status(400);
    }

    @Test
    public void testBackslashPathTraversalRejected() {
        when(mockContext.pathParam("filename")).thenReturn("subdir\\..\\file.json");
        when(mockContext.status(anyInt())).thenReturn(mockContext);

        allureService.getResultFile(mockContext);

        // Should return 400
        verify(mockContext).status(400);
    }

    @Test
    public void testAbsolutePathRejected() {
        // Test absolute paths are rejected
        when(mockContext.pathParam("filename")).thenReturn("/absolute/path.json");
        when(mockContext.status(anyInt())).thenReturn(mockContext);

        allureService.getResultFile(mockContext);

        // Should return 400
        verify(mockContext).status(400);
    }

    @Test
    public void testValidFilenameWithDotsAccepted() {
        // Test valid filename with dots (but not path traversal)
        when(mockContext.pathParam("filename")).thenReturn("my.test.result.json");
        when(mockContext.status(anyInt())).thenReturn(mockContext);

        allureService.getResultFile(mockContext);

        // Should NOT return 400 (file may not exist, but path is valid)
        verify(mockContext, never()).status(400);
    }
}
