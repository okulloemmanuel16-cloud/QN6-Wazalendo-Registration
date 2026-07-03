package com.wazalendo.registration;

public class Member {

    private final String memberId;
    private final String fullName;
    private final String nin;
    private final String phoneNumber;
    private final double initialDeposit;

    public Member(String memberId, String fullName, String nin, String phoneNumber, double initialDeposit) {
        this.memberId = memberId;
        this.fullName = fullName;
        this.nin = nin;
        this.phoneNumber = phoneNumber;
        this.initialDeposit = initialDeposit;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getNin() {
        return nin;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public double getInitialDeposit() {
        return initialDeposit;
    }
}
