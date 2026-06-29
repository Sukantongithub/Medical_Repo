package com.hospital.hrms.service;

import com.hospital.hrms.dao.DashboardDao;
import com.hospital.hrms.model.DashboardStats;
import javafx.collections.ObservableList;

public class DashboardService {
    private final DashboardDao dashboardDao = new DashboardDao();

    public DashboardStats getStats() {
        return dashboardDao.fetchStats();
    }

    public ObservableList<String> getTodayAppointments() {
        return dashboardDao.fetchTodayAppointments();
    }

    public ObservableList<String> getLowStockMedicineAlerts() {
        return dashboardDao.fetchLowStockAlerts();
    }
}
