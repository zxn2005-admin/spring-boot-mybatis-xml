package com.neo.util;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    public void testGenerateToken() {
        String username = "test_user";
        String token = jwtUtil.generateToken(username);
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    public void testGetUsernameFromToken() {
        String username = "test_user";
        String token = jwtUtil.generateToken(username);
        
        String extractedUsername = jwtUtil.getUsernameFromToken(token);
        assertEquals(username, extractedUsername);
    }

    @Test
    public void testValidateToken() {
        String username = "test_user";
        String token = jwtUtil.generateToken(username);
        
        assertTrue(jwtUtil.validateToken(token, username));
        assertFalse(jwtUtil.validateToken(token, "wrong_user"));
    }

    @Test
    public void testGetExpirationDateFromToken() {
        String username = "test_user";
        String token = jwtUtil.generateToken(username);
        
        assertNotNull(jwtUtil.getExpirationDateFromToken(token));
    }
}
