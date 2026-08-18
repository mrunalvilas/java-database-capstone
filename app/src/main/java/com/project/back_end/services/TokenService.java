package com.project.back_end.services;

import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.project.back_end.models.Admin;
import com.project.back_end.models.Doctor;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;

@Component
public class TokenService {

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    /*
     * jwt.secret should be defined in application.properties
     */
    @Value("${jwt.secret}")
    private String secret;

    public TokenService(
            AdminRepository adminRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository) {

        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    /**
     * Generates JWT token using username/email as the identifier.
     */
    public String generateToken(String identifier) {

        Date now = new Date();
        Date expiration = new Date(
                now.getTime() + (7L * 24 * 60 * 60 * 1000)
        );

        return Jwts.builder()
                .subject(identifier)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extracts username/email from JWT token.
     */
    public String extractIdentifier(String token) {

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return claims.getSubject();

        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
 * Extracts email from JWT.
 * For patients and doctors, the JWT subject is their email.
 */
    public String extractEmail(String token) {
        return extractIdentifier(token);
    }

    /**
     * Validates token against the requested user type.
     *
     * user values:
     * "admin"
     * "doctor"
     * "patient"
     */
    public boolean validateToken(String token, String user) {

        try {

            String identifier = extractIdentifier(token);

            if (identifier == null || identifier.isBlank()) {
                return false;
            }

            if (user == null) {
                return false;
            }

            switch (user.toLowerCase()) {

                case "admin":
                    Admin admin = adminRepository.findByUsername(identifier);
                    return admin != null;

                case "doctor":
                    Doctor doctor = doctorRepository.findByEmail(identifier);
                    return doctor != null;

                case "patient":
                    Optional<Patient> patient = patientRepository.findByEmail(identifier);
                    return patient != null;

                default:
                    return false;
            }

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Creates the signing key from jwt.secret.
     */
    public SecretKey getSigningKey() {

        /*
         * jwt.secret must be at least 32 bytes for HS256.
         */
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}