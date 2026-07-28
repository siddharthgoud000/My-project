/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : CaptchaService
 *
 * Description   :
 * This service has been removed as reCAPTCHA functionality is no longer required.
 *
 * Author        : Saketh Kumar
 * 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.service;

import org.springframework.stereotype.Service;

/**
 * Placeholder class - reCAPTCHA functionality has been removed.
 */
@Service
public class CaptchaService {

    /**
     * This method always returns true as CAPTCHA verification is no longer required.
     *
     * @param token CAPTCHA token (no longer used)
     * @return true always
     */
    public boolean verifyCaptcha(String token) {
        /** CAPTCHA verification removed - always return true */
        return true;
    }
}
