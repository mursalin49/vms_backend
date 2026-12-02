package com.stark.vms.payload;

import java.math.BigDecimal;

public record MonthlyMaintenanceReport(String month, BigDecimal cost, long records) {}
