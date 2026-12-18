package com.sketchverse.task_manager_backend.service;


import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.sketchverse.task_manager_backend.exception.InvalidTaskInputException;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTService {
    private String secretKey = "";

    public JWTService()
    {
        try {
            KeyGenerator keyGen =  KeyGenerator.getInstance("hmacSHA256");
            SecretKey sk = keyGen.generateKey();
            secretKey = Base64.getEncoder().encodeToString(sk.getEncoded());
        } catch(NoSuchAlgorithmException e)
        {
            throw new InvalidTaskInputException("No such algorithm found!");
        }
    }
    //generating the authenticated jwt bearer token
    public String generateToken(String username) 
    {
        //claims that we need to add to our jwt key
        Map<String, Object> claims = new HashMap<>(); 
        return Jwts.builder()
                .claims()
                .add(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                //key stays valid for 30 mins
                .expiration(new Date(System.currentTimeMillis()+ 1000*60*30))
                .and()
                .signWith(getKey())
                .compact();
    }

    //SecretKey (instead of Key) because verifyWith() below needs a SecretKey
    private SecretKey getKey()
    {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    //reads the token: checks its signature with our key and returns the data (claims) stored inside it
    //throws an exception if the token was tampered with or has expired
    private Claims extractAllClaims(String token)
    {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    //the username was stored as the "subject" when we generated the token
    public String extractUsername(String token)
    {
        return extractAllClaims(token).getSubject();
    }

    //the token is valid if it belongs to this user and has not expired yet
    public boolean validateToken(String token, UserDetails userDetails)
    {
        String username = extractUsername(token);
        Date expiration = extractAllClaims(token).getExpiration();

        return username.equals(userDetails.getUsername()) && expiration.after(new Date());
    }
    
}
