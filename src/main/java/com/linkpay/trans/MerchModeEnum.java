package com.linkpay.trans;

public enum MerchModeEnum {

    /**
     * 商户模式
     */
    L1_MERCH(1, "TX Merchant"),
    L2_MERCH(2, "Real Merchant"),
    ;

    private final int code;
    private final String type;

    MerchModeEnum(int code, String type) {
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
