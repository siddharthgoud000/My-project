/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : UserDTO
 *
 * Description   :
 * This Data Transfer Object (DTO) is used to transfer
 * user information between different layers of the application.
 * It contains only the required user details.
 *
 * Author        : Siddharth
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.dto;

import lombok.*;

/**
 * Stores user data that is exchanged between
 * the controller and service layers.
 */
/**
 * Represents the UserDTO Java component.
 *
 * @author Siddharth
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    /** User's email address. */
    private String email;

    /** User's phone number. */
    private String phone;

    /** User's full name. */
    private String name;

    /**
     * Returns the user's email address.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email address.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the user's phone number.
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the user's phone number.
     */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Returns the user's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the user's name.
     */
    public void setName(String name) {
        this.name = name;
    }
}
