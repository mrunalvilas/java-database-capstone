package com.project.back_end.services;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class TokenService {

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;


    // Constructor Injection
    public TokenService(
            AdminRepository adminRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository) {

        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }


    // Get signing key
    private Key getSigningKey() {

        return Keys.hmacShaKeyFor(
                jwtSecret.getBytes(StandardCharsets.UTF_8)
        );
    }


    // Generate JWT token
    public String generateToken(String email) {

        Date now = new Date();

        Date expiration =
                new Date(now.getTime() + (7L * 24 * 60 * 60 * 1000));

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }


    // Extract email from JWT token
    public String extractEmail(String token) {

        Claims claims =
                Jwts.parser()
                        .verifyWith(
                                (javax.crypto.SecretKey) getSigningKey()
                        )
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

        return claims.getSubject();
    }


    // Validate token for a specific role
    public boolean validateToken(
            String token,
            String role) {

        try {

            String email = extractEmail(token);

            if ("admin".equalsIgnoreCase(role)) {

                return adminRepository
                        .findByUsername(email)
                        .isPresent();

            } else if ("doctor".equalsIgnoreCase(role)) {

                return doctorRepository
                        .findByEmail(email)
                        .isPresent();

            } else if ("patient".equalsIgnoreCase(role)) {

                return patientRepository
                        .findByEmail(email)
                        .isPresent();

            }

            return false;

        } catch (Exception e) {

            return false;
        }
    }
}