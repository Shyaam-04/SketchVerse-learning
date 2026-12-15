package com.sketchverse.task_manager_backend.service;

import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.sketchverse.task_manager_backend.exception.InvalidTaskInputException;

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

    private Key getKey()
    {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
}
