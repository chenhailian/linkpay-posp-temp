package com.linkpay.trans;

public enum ServiceFeeStatusEnum {

    /**
     * 交易状态
     */
    NO_REQUIRED(1, "No Service Fee Required"),
    PENDING(2, "Service Fee Pending"),
    PAID(3, "Service Fee Paid"),
    ;

    private final int code;
    private final String status;

    ServiceFeeStatusEnum(int code, String status) {
        this.code = code;
        this.status = status;
    }

    public int getCode() {
        return code;
    }

    public String getStatus() {
        return status;
    }
}
