package com.paypilot.entity;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Entity
 * File          : Frequency.java
 * Description   : Defines the Java component for Frequency.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

/**
 * Project : PayPilot
 * Module  : Manage Bills
 * Class   : Frequency
 * Author        : Yashaswini
 * Date    : 07-07-2026
 *
 * Description:
 * Defines the available frequencies for a bill.
 * It is used to identify whether a bill occurs once
 * or repeats at regular intervals.
 */
/**
 * Represents the Frequency Java component.
 *
 * @author Yashaswini
 */

public enum Frequency {

    /** Bill occurs only one time. */
    ONCE,

    /** Bill repeats every week. */
    WEEKLY,

    /** Bill repeats every month. */
    MONTHLY,

    /** Bill repeats every year. */
    YEARLY
}
