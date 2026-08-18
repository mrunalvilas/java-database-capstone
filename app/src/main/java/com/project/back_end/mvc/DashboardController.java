package com.project.back_end.mvc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import com.project.back_end.services.Service;

@Controller
public class DashboardController {

    /*
     * Shared service used for token validation.
     */
    @Autowired
    private Service service;


    /*
     * =========================================================
     * ADMIN DASHBOARD
     * =========================================================
     *
     * Handles:
     * GET /adminDashboard/{token}
     */
    @GetMapping("/adminDashboard/{token}")
    public String adminDashboard(
            @PathVariable String token) {

        /*
         * Validate the token for the Admin role.
         */
        ResponseEntity<Map<String, String>> validation =
        service.validateToken(token, "admin");

        if (validation.getStatusCode().is2xxSuccessful()) {
            return "admin/adminDashboard";
        }

        String error = validation.getBody() != null
                ? validation.getBody().get("message")
                : "Invalid or expired token";

        /*
         * If token is invalid, redirect to login/home page.
         */
        return "redirect:/";
    }


    /*
     * =========================================================
     * DOCTOR DASHBOARD
     * =========================================================
     *
     * Handles:
     * GET /doctorDashboard/{token}
     */
    @GetMapping("/doctorDashboard/{token}")
    public String doctorDashboard(
            @PathVariable String token) {

        /*
         * Validate the token for the Doctor role.
         */

        ResponseEntity<Map<String, String>> validation = service.validateToken(token, "doctor");

        if (validation.getStatusCode().is2xxSuccessful()) {
            return "doctor/doctorDashboard";
        }

        String error = validation.getBody() != null
                ? validation.getBody().get("message")
                : "Invalid or expired token";


        /*
         * If token is invalid, redirect to home/login.
         */
        return "redirect:/";
    }
}