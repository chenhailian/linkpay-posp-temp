package com.linkpay.channel.inter;

import org.jpos.transaction.Context;

import com.linkpay.channel.abs.ResponseEntity;

/**
 * HTTP渠道转发接口
 *
 * @project linkpay-posp
 * @author RICH
 * @date 2025-11-27
 */
public interface HttpChannelRedirect extends ChannelRedirect {

    /**
     * 执行HTTP交易
     *
     * @param context 上下文
     * @return 响应实体
     * @throws Exception
     */
    public ResponseEntity executeHttpTransaction(Context context) throws Exception;
}
