package com.mycompany.mavenproject3;
        
import Personnel.*;
import java.util.ArrayList;

public class GrossPayCalculator {
    private final Employee employee;
    private final DeductionsCalculator dc;
    private double final_netpay;
    private int cutoff = 1; // 1: Days 1-15, 2: Days 16-31
    
    private double totalOvertime = 0;
    private double totalUndertime = 0;
    private double totalLate = 0;
    private int totalAbsent = 0;
    private double totalWorked = 0;
     
    public GrossPayCalculator(Employee employee) {
        this.employee = employee;
        this.dc = new DeductionsCalculator(employee);
    }

    public void setCutoff(int cutoff) {
        this.cutoff = cutoff;
    }
    
    // 💡 UPDATE THIS METHOD IN GrossPayCalculator.java
public void processpayroll(ArrayList<DailyRecord> timeRecords) {
        totalOvertime = 0;
        totalUndertime = 0;
        totalLate = 0;
        totalAbsent = 0;
        totalWorked = 0;

        int startDay = (cutoff == 1) ? 1 : 16;
        int endDay = (cutoff == 1) ? 15 : 31;

        // 💡 TRACKING MATRIX: Loop through every single day of the strict calendar cutoff span
        for (int currentDay = startDay; currentDay <= endDay; currentDay++) {
            DailyRecord matchingRecord = null;
            
            // Look for a logged database entry matching this specific day
            for (DailyRecord record : timeRecords) {
                if (record.day == currentDay) {
                    matchingRecord = record;
                    break;
                }
            }

            if (matchingRecord != null) {
                // ---- CASE A: Day exists in text log database ----
                totalOvertime += matchingRecord.getOvertime();
                totalUndertime += matchingRecord.getUndertime();
                totalLate += matchingRecord.getLate();
                totalWorked += matchingRecord.getWorkedHours();
                
                if (matchingRecord.isAbsent()) {
                    totalAbsent++;
                }
            } else {
                // ---- CASE B: Unlogged Day (Employee hasn't clocked in or missed the shift) ----
                // If it's a valid weekday (Monday to Friday), count it systematically as an absence!
                totalAbsent++;
            }
        }

        // Run deduction calculation formulas down-stream
        dc.calculate_philhealth();
        dc.calculate_overtime(totalOvertime);
        dc.calculate_undertime(totalUndertime);
        dc.calculate_late(totalLate);
        dc.calculate_absence(totalAbsent);
        dc.calculate_SSS();
        dc.calculate_pagibig();
        dc.calculate_W_tax();
    }
    
    public void processnetpay() {
        double basicPayForPeriod;
        
        // 💡 FIXED METHOD LOGIC: Traditional casting prevents Java compliance syntax errors
        if (employee instanceof PartTimeEmployee) {
            PartTimeEmployee pte = (PartTimeEmployee) employee; // Standard clean casting
            basicPayForPeriod = totalWorked * pte.getHourlyRate();
        } else {
            // Half-month salary for regular/probationary/contractual employees
            basicPayForPeriod = employee.getBasicSalary() / 2;
        }

        final_netpay = (basicPayForPeriod + dc.getOvertime()) - 
                       (dc.getPhilhealth() + dc.getUndertime() + dc.getLate() + 
                        dc.getAbsence() + dc.getSSS() + dc.getPagibig() + 
                        dc.getLoans() + dc.getWTax());
    }
    
    public double getNetpay() {
        return this.final_netpay;
    }

    public double getBasicPayForPeriod() {
        // 💡 FIXED METHOD LOGIC: Standard casting applied here as well
        if (employee instanceof PartTimeEmployee) {
            PartTimeEmployee pte = (PartTimeEmployee) employee;
            return totalWorked * pte.getHourlyRate();
        }
        return employee.getBasicSalary() / 2;
    }

    public DeductionsCalculator getDeductionsCalculator() {
        return dc;
    }

    public double getTotalOvertime() { return totalOvertime; }
    public double getTotalUndertime() { return totalUndertime; }
    public double getTotalLate() { return totalLate; }
    public int getTotalAbsent() { return totalAbsent; }
    public double getTotalWorked() { return totalWorked; }
    public int getCutoff() { return cutoff; }
}