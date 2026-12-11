package org.example.providersystem.model;

import java.time.LocalDate;

/**
 * Класс-модель, описывающий одного абонента.
 * Соответствует таблице subscribers в БД.
 */
public class Subscriber {

    private int id;
    private String fullName;
    private String address;
    private String phone;
    private String accountNumber;
    private LocalDate contractDate;

    // Конструктор без параметров (нужен для JavaFX)
    public Subscriber() {}

    // Полный конструктор
    public Subscriber(int id, String fullName, String address, String phone,
                      String accountNumber, LocalDate contractDate) {
        this.id = id;
        this.fullName = fullName;
        this.address = address;
        this.phone = phone;
        this.accountNumber = accountNumber;
        this.contractDate = contractDate;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public LocalDate getContractDate() { return contractDate; }
    public void setContractDate(LocalDate contractDate) { this.contractDate = contractDate; }
}