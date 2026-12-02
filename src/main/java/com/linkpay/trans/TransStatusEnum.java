package com.linkpay.trans;

public enum TransStatusEnum {

    /**
     * 交易状态
     */
    PENDING(1, "PENDING"),
    SUCCESS(2, "SUCCESSFUL"),
    FAIL(3, "FAIL"),
    VOIDED(4, "VOIDED"),
    REFUNDED(5, "REFUNDED"),
    REVERSED(6, "REVERSED"),
    ;

    private final int code;
    private final String status;

    TransStatusEnum(int code, String status) {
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
