package com.stark.vms.payload;

import java.math.BigDecimal;
import java.util.List;

public record MaintenanceReportResponse(BigDecimal totalCost, long totalRecords,
                                        List<MonthlyMaintenanceReport> monthlyBreakdown) {}
