package com.linkpay.util;

import com.alibaba.fastjson2.JSONObject;
import com.linkpay.framework.util.Config;

import java.util.Arrays;
import java.util.stream.Collectors;

public class KitUtil {

    // 或者更严格（去除每个元素的前后空格）：
    public static boolean chkIfSNInMockList(String serialno, String remark) {
        if (serialno == null || remark == null || remark.trim().isEmpty()) {
            return false;
        }

        JSONObject devInfo = JSONObject.parseObject(remark);
        String devList = devInfo.getString("devList");

        return  Arrays.stream(devList.split(","))
                .map(String::trim)  // 去除 " A , B " 中的空格
                .collect(Collectors.toList())
                .contains(serialno);
    }
}
