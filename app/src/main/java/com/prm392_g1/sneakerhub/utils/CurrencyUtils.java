package com.prm392_g1.sneakerhub.utils;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyUtils {

    private static final DecimalFormat VND_FORMAT = new DecimalFormat("#,###");

    /**
     * Format price to VND currency string
     * @param amount the amount to format
     * @return formatted string with VND symbol
     */
    public static String formatVND(double amount) {
        return VND_FORMAT.format(amount) + " VND";
    }

    /**
     * Format price to VND currency string without decimal places
     * @param amount the amount to format
     * @return formatted string with VND symbol
     */
    public static String formatVNDShort(long amount) {
        return VND_FORMAT.format(amount) + " VND";
    }

    /**
     * Get Vietnamese Locale for number formatting
     * @return Vietnamese Locale
     */
    public static Locale getVietnameseLocale() {
        return new Locale("vi", "VN");
    }

    /**
     * Convert USD to VND (approximate rate)
     * @param usdAmount amount in USD
     * @return amount in VND
     */
    public static double convertUSDToVND(double usdAmount) {
        // Approximate exchange rate: 1 USD = 24,000 VND
        return usdAmount * 24000;
    }
}
