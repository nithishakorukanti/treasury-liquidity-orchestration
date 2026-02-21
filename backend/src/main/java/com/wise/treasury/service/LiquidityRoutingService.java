package com.wise.treasury.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.util.Map;

@Service
public class LiquidityRoutingService {

    private static final Map<String, BigDecimal> ROUTE_FEE = Map.of(
            "SEPA_FAST", new BigDecimal("1.20"),
            "SWIFT_STANDARD", new BigDecimal("5.10"),
            "LOCAL_PARTNER", new BigDecimal("2.40")
    );

    public String selectBestRoute(String sourceCurrency, String destinationCurrency, BigDecimal amount) {
        DayOfWeek day = ZonedDateTime.now().getDayOfWeek();
        boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;

        if ("EUR".equals(sourceCurrency) && "EUR".equals(destinationCurrency) && !weekend) {
            return "SEPA_FAST";
        }

        if (amount.compareTo(new BigDecimal("100000")) > 0) {
            return "LOCAL_PARTNER";
        }

        return "SWIFT_STANDARD";
    }

    public BigDecimal estimateFee(String route) {
        return ROUTE_FEE.getOrDefault(route, new BigDecimal("7.50"));
    }
}
