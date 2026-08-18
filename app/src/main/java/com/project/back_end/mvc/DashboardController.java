package com.project.back_end.mvc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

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
        String error =
                service.validateToken(token, "admin");


        /*
         * If token is valid, open Admin Dashboard.
         */
        if (error == null || error.isEmpty()) {

            return "admin/adminDashboard";
        }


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
        String error =
                service.validateToken(token, "doctor");


        /*
         * If token is valid, open Doctor Dashboard.
         */
        if (error == null || error.isEmpty()) {

            return "doctor/doctorDashboard";
        }


        /*
         * If token is invalid, redirect to home/login.
         */
        return "redirect:/";
    }
}