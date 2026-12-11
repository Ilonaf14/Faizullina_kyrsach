package org.example.providersystem.model;

import java.math.BigDecimal;

public class Tariff {
    private int id;
    private String name;
    private String speedIn;
    private String speedOut;
    private BigDecimal monthlyFee;

    public Tariff() {}

    public Tariff(int id, String name, String speedIn, String speedOut, BigDecimal monthlyFee) {
        this.id = id;
        this.name = name;
        this.speedIn = speedIn;
        this.speedOut = speedOut;
        this.monthlyFee = monthlyFee;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpeedIn() { return speedIn; }
    public void setSpeedIn(String speedIn) { this.speedIn = speedIn; }

    public String getSpeedOut() { return speedOut; }
    public void setSpeedOut(String speedOut) { this.speedOut = speedOut; }

    public BigDecimal getMonthlyFee() { return monthlyFee; }
    public void setMonthlyFee(BigDecimal monthlyFee) { this.monthlyFee = monthlyFee; }
}
