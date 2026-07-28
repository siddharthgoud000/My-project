package com.paypilot.entity;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Entity
 * File          : Category.java
 * Description   : Defines the Java component for Category.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

/**
 * Project : PayPilot
 * Module  : Manage Bills
 * Class   : Category
 * Author        : Yashaswini
 * Date    : 07-07-2026
 *
 * Description:
 * This enum defines the available bill categories used in the
 * PayPilot application. It helps maintain consistent category
 * values throughout the system.
 */
/**
 * Represents the Category Java component.
 *
 * @author Yashaswini
 */

public enum Category {

    /** Utility bills like electricity, water, and gas. */
    UTILITIES,

    /** House or apartment rent. */
    RENT,

    /** Daily grocery expenses. */
    GROCERIES,

    /** Entertainment-related expenses. */
    ENTERTAINMENT,

    /** Subscription services like Netflix or Spotify. */
    SUBSCRIPTION,

    /** Travel and transportation expenses. */
    TRANSPORT,

    /** Insurance-related payments. */
    INSURANCE,

    /** Other expenses that don't fit the above categories. */
    OTHER
}
