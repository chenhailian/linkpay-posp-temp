package com.linkpay.channel.inter;

import org.jpos.iso.ISOMsg;
import org.jpos.iso.packager.GenericPackager;

/**
 * 各个渠道的处理接口
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-10-20 下午11:08:28
 */
public interface Handler {

	/**
	 * 获取渠道信息的AppCode<br/>
	 * 注意，由于可能接多个渠道使用同一套代码，因此，不采用channelCode，而使用appCode。
	 *
	 * @return
	 */
	public String getAppCode();

	/**
	 * 获取渠道名称
	 *
	 * @return
	 */
	public String getName();

	/**
	 * 获取渠道的TPDU
	 *
	 * @return
	 */
	public String getTpdu();

	/**
	 * 获取报文头的解析器
	 * @return
	 */
	public GenericPackager getHeadPackager();

	/**
	 * 获取报文体的解析器
	 * @return
	 */
	public GenericPackager getBodyPackager();

	/**
	 * 获取报文的唯一标识<br/>
	 * 目前的情况：<br/>
	 * 对于燎原通道，其中支持钱宝(商户号848开头)的接口返回的报文头会被重新定义，因此,判断报文头里面为848的时候，取关键字的时候要从报文体里面取；
	 * 但是里面的其它通道则从报文头里面取。<br/>
	 * 对于开店宝通道，由于上游不会改变报文头，所以取关键字的时候使用报文头的第2域。<br/>
	 * 对于畅捷通道，由于上游会改变报文头，所以取关键字的时候，从报文体里面取。<br/>
	 *
	 * @param msg
	 * @return
	 */
	public String getPacketKey(ISOMsg msg);

}
