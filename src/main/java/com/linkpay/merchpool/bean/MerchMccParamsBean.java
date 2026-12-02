package com.linkpay.merchpool.bean;

import java.math.BigDecimal;

import com.linkpay.framework.bean.AbstractBean;

/**
 * MCC码参数配置实体类
 * 对应数据库表: merch_mcc_params
 *
 * @project linkpay-posp-merch-pool
 * @author CHAN
 * @date 2026-01-21
 */
public class MerchMccParamsBean extends AbstractBean {

	/**
	 * 主键ID
	 */
	private int id;

	/**
	 * 渠道代码
	 */
	private String channelCode;
	/**
	 * 渠道名称
	 */
	private String channelName;

	/**
	 * MCC码
	 */
	private String mccCode;

	/**
	 * MCC名称
	 */
	private String mccName;

	/**
	 * 产品描述
	 */
	private String productDesc;

	/**
	 * 是否检查单笔交易限额: 1-是, 0-否
	 */
	private Integer chkTxnAmtLimit;

	/**
	 * 单笔交易限额
	 */
	private BigDecimal txnAmtLimit;

	/**
	 * 是否检查交易有效时间: 1-是, 0-否
	 */
	private Integer chkTxnValidTime;

	/**
	 * 交易有效开始时间(HH:MM)
	 */
	private String txnValidStartTime;

	/**
	 * 交易有效结束时间(HH:MM)
	 */
	private String txnValidEndTime;

	/**
	 * 是否检查当日累计限额: 1-是, 0-否
	 */
	private Integer chkDailyAmtLimit;

	/**
	 * 当日累计限额
	 */
	private BigDecimal dailyAmtLimit;

	/**
	 * 是否检查当月累计限额: 1-是, 0-否
	 */
	private Integer chkMonthlyAmtLimit;

	/**
	 * 当月累计限额
	 */
	private BigDecimal monthlyAmtLimit;

	/**
	 * 是否检查交易最小间隔时间: 1-是, 0-否
	 */
	private Integer chkTxnMinIntervalMin;

	/**
	 * 同一张卡同一个商户交易最小间隔时间(分钟)
	 */
	private Integer txnMinIntervalMin;



	// 至少要达到这个时间才释放该商户的使用权，选中时间应该是左区间时间到右区间时间的一个随机值
	/**
	 * 同一商户被选中时间的左区间时间单位秒
	 */
	private Integer leftIntervalSec;

	/**
	 * 同一商户被选中时间的右区间时间单位秒
	 */
	private Integer rightIntervalSec;
	/**
	 * 创建时间
	 */
	private String addTime;

	/**
	 * 更新时间
	 */
	private String updateTime;

	// Getter and Setter methods

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getChannelCode() {
		return channelCode;
	}

	public void setChannelCode(String channelCode) {
		this.channelCode = channelCode;
	}

	public String getChannelName() {
		return channelName;
	}

	public void setChannelName(String channelName) {
		this.channelName = channelName;
	}

	public String getMccCode() {
		return mccCode;
	}

	public void setMccCode(String mccCode) {
		this.mccCode = mccCode;
	}

	public String getMccName() {
		return mccName;
	}

	public void setMccName(String mccName) {
		this.mccName = mccName;
	}

	public String getProductDesc() {
		return productDesc;
	}

	public void setProductDesc(String productDesc) {
		this.productDesc = productDesc;
	}

	public Integer getChkTxnAmtLimit() {
		return chkTxnAmtLimit;
	}

	public void setChkTxnAmtLimit(Integer chkTxnAmtLimit) {
		this.chkTxnAmtLimit = chkTxnAmtLimit;
	}

	public BigDecimal getTxnAmtLimit() {
		return txnAmtLimit;
	}

	public void setTxnAmtLimit(BigDecimal txnAmtLimit) {
		this.txnAmtLimit = txnAmtLimit;
	}

	public Integer getChkTxnValidTime() {
		return chkTxnValidTime;
	}

	public void setChkTxnValidTime(Integer chkTxnValidTime) {
		this.chkTxnValidTime = chkTxnValidTime;
	}

	public String getTxnValidStartTime() {
		return txnValidStartTime;
	}

	public void setTxnValidStartTime(String txnValidStartTime) {
		this.txnValidStartTime = txnValidStartTime;
	}

	public String getTxnValidEndTime() {
		return txnValidEndTime;
	}

	public void setTxnValidEndTime(String txnValidEndTime) {
		this.txnValidEndTime = txnValidEndTime;
	}

	public Integer getChkDailyAmtLimit() {
		return chkDailyAmtLimit;
	}

	public void setChkDailyAmtLimit(Integer chkDailyAmtLimit) {
		this.chkDailyAmtLimit = chkDailyAmtLimit;
	}

	public BigDecimal getDailyAmtLimit() {
		return dailyAmtLimit;
	}

	public void setDailyAmtLimit(BigDecimal dailyAmtLimit) {
		this.dailyAmtLimit = dailyAmtLimit;
	}

	public Integer getChkMonthlyAmtLimit() {
		return chkMonthlyAmtLimit;
	}

	public void setChkMonthlyAmtLimit(Integer chkMonthlyAmtLimit) {
		this.chkMonthlyAmtLimit = chkMonthlyAmtLimit;
	}

	public BigDecimal getMonthlyAmtLimit() {
		return monthlyAmtLimit;
	}

	public void setMonthlyAmtLimit(BigDecimal monthlyAmtLimit) {
		this.monthlyAmtLimit = monthlyAmtLimit;
	}

	public Integer getChkTxnMinIntervalMin() {
		return chkTxnMinIntervalMin;
	}

	public void setChkTxnMinIntervalMin(Integer chkTxnMinIntervalMin) {
		this.chkTxnMinIntervalMin = chkTxnMinIntervalMin;
	}

	public Integer getTxnMinIntervalMin() {
		return txnMinIntervalMin;
	}

	public void setTxnMinIntervalMin(Integer txnMinIntervalMin) {
		this.txnMinIntervalMin = txnMinIntervalMin;
	}

	public Integer getLeftIntervalSec() {
		return leftIntervalSec;
	}

	public void setLeftIntervalSec(Integer leftIntervalSec) {
		this.leftIntervalSec = leftIntervalSec;
	}
	public Integer getRightIntervalSec() {
		return rightIntervalSec;
	}
	public void setRightIntervalSec(Integer rightIntervalSec) {
		this.rightIntervalSec = rightIntervalSec;
	}
	public String getAddTime() {
		return addTime;
	}

	public void setAddTime(String addTime) {
		this.addTime = addTime;
	}

	public String getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(String updateTime) {
		this.updateTime = updateTime;
	}

	@Override
	public String toString() {
		return "MerchMccParamsBean{" +
				"mccCode='" + mccCode + '\'' +
				", mccName='" + mccName + '\'' +
				", txnAmtLimit=" + txnAmtLimit +
				", validTime=" + txnValidStartTime + "~" + txnValidEndTime +
				", dailyAmtLimit=" + dailyAmtLimit +
				", monthlyAmtLimit=" + monthlyAmtLimit +
				", minIntervalMin=" + txnMinIntervalMin +
				'}';
	}
}
