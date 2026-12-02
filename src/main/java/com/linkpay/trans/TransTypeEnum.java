package com.linkpay.trans;

public enum TransTypeEnum {

    /**
     * 交易类型
     */
    POS(1, "POS"),
    QUICKPAY(2, "QUICKPAY"),
    QR(3, "QR"),
    VIP(4, "VIP"),
    QPAY(5, "Qpay"),
    SERVICE(6, "Service"),
    COMMFEE(7, "Commfee"),
    ;

    private final int code;
    private final String type;

    TransTypeEnum(int code, String type) {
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
