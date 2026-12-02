package com.linkpay.trans;

public enum CardTypeEnum {

    /**
     * 卡类型
     */
    SCAN(0, "QR Code"),
    CREDIT(1, "Credit"),
    DEBIT(2, "Debit"),
    ;

    private final int code;
    private final String type;

    CardTypeEnum(int code, String type) {
        this.code = code;
        this.type = type;
    }

    public int getCode() {
        return code;
    }

    public String getType() {
        return type;
    }
}
