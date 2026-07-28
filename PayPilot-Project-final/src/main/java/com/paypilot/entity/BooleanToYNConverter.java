package com.paypilot.entity;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Entity
 * File          : BooleanToYNConverter.java
 * Description   : Defines the Java component for BooleanToYNConverter.
 * Author        : Yashaswini
 * Created Date  :24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Project : PayPilot
 * Module  : Manage Bills
 * Class   : BooleanToYNConverter
 * Author        : Yashaswini
 * Date    : 07-07-2026
 *
 * Description:
 * Converts Boolean values to "Y" or "N" when storing data
 * in the database and converts them back to Boolean values
 * when reading data from the database.
 */
/**
 * Represents the BooleanToYNConverter Java component.
 *
 * @author Yashaswini
 */

@Converter(autoApply = true)
public class BooleanToYNConverter implements AttributeConverter<Boolean, String> {

    /**
     * Converts a Boolean value into "Y" or "N"
     * before saving it to the database.
     */
    @Override
    public String convertToDatabaseColumn(Boolean value) {
        return (value != null && value) ? "Y" : "N";
    }

    /**
     * Converts the database value ("Y" or "N")
     * back into a Boolean value.
     */
    @Override
    public Boolean convertToEntityAttribute(String dbData) {
        return "Y".equalsIgnoreCase(dbData);
    }
}
