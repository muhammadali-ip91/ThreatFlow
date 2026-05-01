package com.example.ThreatFlow.utils;

import java.util.regex.Pattern;

/**
 * Utility class for validating IOCs (Indicators of Compromise)
 */
public class IOCValidator {

    // IP Address pattern (IPv4)
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    );

    // Domain pattern
    private static final Pattern DOMAIN_PATTERN = Pattern.compile(
            "^(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?$",
            Pattern.CASE_INSENSITIVE
    );

    /**
     * Validate if the given string is a valid IPv4 address
     */
    public static boolean isValidIPAddress(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        return IPV4_PATTERN.matcher(ip).matches();
    }

    /**
     * Validate if the given string is a valid domain name
     */
    public static boolean isValidDomain(String domain) {
        if (domain == null || domain.isEmpty() || domain.length() > 253) {
            return false;
        }
        return DOMAIN_PATTERN.matcher(domain).matches();
    }

    /**
     * Determine the type of IOC (IP_ADDRESS or DOMAIN)
     */
    public static String determineIOCType(String indicator) {
        if (isValidIPAddress(indicator)) {
            return "IP_ADDRESS";
        } else if (isValidDomain(indicator)) {
            return "DOMAIN";
        }
        return "UNKNOWN";
    }

    /**
     * Check if the indicator is a valid IOC
     */
    public static boolean isValidIOC(String indicator) {
        return isValidIPAddress(indicator) || isValidDomain(indicator);
    }
}
