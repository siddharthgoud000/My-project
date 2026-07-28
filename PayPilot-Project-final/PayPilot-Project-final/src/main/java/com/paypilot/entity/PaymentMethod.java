package com.paypilot.entity;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Entity
 * File          : PaymentMethod.java
 * Description   : Defines the Java component for PaymentMethod.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

/**
 * Project : PayPilot
 * Module  : Manage Bills
 * Class   : PaymentMethod
 * Author        : Yashaswini
 * Date    : 07-07-2026
 *
 * Description:
 * Defines the available payment methods that can be
 * used while paying a bill in the PayPilot application.
 */
/**
 * Represents the PaymentMethod Java component.
 *
 * @author Yashaswini
 */

public enum PaymentMethod {

    /** Payment made using UPI applications. */
    UPI,

    /** Payment made using cash. */
    CASH,

    /** Payment made using a bank card. */
    CARD,

    /** Payment made using a cheque. */
    CHEQUE
}
