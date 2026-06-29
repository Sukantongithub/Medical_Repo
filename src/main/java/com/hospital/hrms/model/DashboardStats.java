package com.hospital.hrms.model;

public class DashboardStats {
    private final long todayAppointments;
    private final long availableBeds;
    private final long lowStockItems;
    private final double todayRevenue;

    public DashboardStats(long todayAppointments, long availableBeds, long lowStockItems, double todayRevenue) {
        this.todayAppointments = todayAppointments;
        this.availableBeds = availableBeds;
        this.lowStockItems = lowStockItems;
        this.todayRevenue = todayRevenue;
    }

    public long getTodayAppointments() {
        return todayAppointments;
    }

    public long getAvailableBeds() {
        return availableBeds;
    }

    public long getLowStockItems() {
        return lowStockItems;
    }

    public double getTodayRevenue() {
        return todayRevenue;
    }
}
