package com.linkpay.merchpool.bean;

import java.math.BigDecimal;
import java.util.Date;

import com.linkpay.framework.bean.AbstractBean;

/**
 * 商户池基础信息实体类
 * 对应数据库表: merch_pool
 *
 * @project linkpay-posp-merch-pool
 * @author CHAN
 * @date 2026-01-21
 */
public class MerchPoolBean extends AbstractBean {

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
	 * 设备ID/渠道商户号
	 */
	private String deviceId;

	/**
	 * 用户名
	 */
	private String username;

	/**
	 * 密码
	 */
	private String password;

	/**
	 * 商户状态: 1-启用, 0-禁用
	 */
	private Integer merchStatus;

	/**
	 * 是否检查商户有效期: 1-是, 0-否
	 */
	private Integer chkMerchValidDate;

	/**
	 * 商户有效期开始日期
	 */
	private Date merchValidStartDate;

	/**
	 * 商户有效期结束日期
	 */
	private Date merchValidEndDate;

	/**
	 * 地址信息
	 */
	private String addrInfo;

	/**
	 * 是否检查省份: 1-是, 0-否
	 */
	private Integer chkAddrProvince;

	/**
	 * 省份名称
	 */
	private String addrProvinceName;

	/**
	 * 省份代码
	 */
	private String addrProvinceCode;

	/**
	 * 是否检查城市: 1-是, 0-否
	 */
	private Integer chkAddrCity;

	/**
	 * 城市名称
	 */
	private String addrCityName;

	/**
	 * 城市代码
	 */
	private String addrCityCode;

	/**
	 * 是否检查地区: 1-是, 0-否
	 */
	private Integer chkAddrDistrict;

	/**
	 * 地区名称
	 */
	private String addrDistrictName;

	/**
	 * 地区代码
	 */
	private String addrDistrictCode;

	/**
	 * 累计命中次数
	 */
	private Integer hitCount;

	/**
	 * 最后一次命中时间
	 */
	private Date lastHitTime;

	/**
	 * 下次允许使用的时间
	 */
	private Date nextAllowTime;

	/**
	 * 审核时间
	 */
	private Date auditTime;

	/**
	 * 当日日期
	 */
	private String totalDailyDate;

	/**
	 * 当日累计金额
	 */
	private BigDecimal totalDailyAmount;

	/**
	 * 当月日期
	 */
	private String totalMonthlyDate;

	/**
	 * 当月累计金额
	 */
	private BigDecimal totalMonthlyAmount;

	/**
	 * 备注
	 */
	private String remark;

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

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Integer getMerchStatus() {
		return merchStatus;
	}

	public void setMerchStatus(Integer merchStatus) {
		this.merchStatus = merchStatus;
	}

	public Integer getChkMerchValidDate() {
		return chkMerchValidDate;
	}

	public void setChkMerchValidDate(Integer chkMerchValidDate) {
		this.chkMerchValidDate = chkMerchValidDate;
	}

	public Date getMerchValidStartDate() {
		return merchValidStartDate;
	}

	public void setMerchValidStartDate(Date merchValidStartDate) {
		this.merchValidStartDate = merchValidStartDate;
	}

	public Date getMerchValidEndDate() {
		return merchValidEndDate;
	}

	public void setMerchValidEndDate(Date merchValidEndDate) {
		this.merchValidEndDate = merchValidEndDate;
	}

	public String getAddrInfo() {
		return addrInfo;
	}

	public void setAddrInfo(String addrInfo) {
		this.addrInfo = addrInfo;
	}

	public Integer getChkAddrProvince() {
		return chkAddrProvince;
	}

	public void setChkAddrProvince(Integer chkAddrProvince) {
		this.chkAddrProvince = chkAddrProvince;
	}

	public String getAddrProvinceName() {
		return addrProvinceName;
	}

	public void setAddrProvinceName(String addrProvinceName) {
		this.addrProvinceName = addrProvinceName;
	}

	public String getAddrProvinceCode() {
		return addrProvinceCode;
	}

	public void setAddrProvinceCode(String addrProvinceCode) {
		this.addrProvinceCode = addrProvinceCode;
	}

	public Integer getChkAddrCity() {
		return chkAddrCity;
	}

	public void setChkAddrCity(Integer chkAddrCity) {
		this.chkAddrCity = chkAddrCity;
	}

	public String getAddrCityName() {
		return addrCityName;
	}

	public void setAddrCityName(String addrCityName) {
		this.addrCityName = addrCityName;
	}

	public String getAddrCityCode() {
		return addrCityCode;
	}

	public void setAddrCityCode(String addrCityCode) {
		this.addrCityCode = addrCityCode;
	}

	public Integer getChkAddrDistrict() {
		return chkAddrDistrict;
	}

	public void setChkAddrDistrict(Integer chkAddrDistrict) {
		this.chkAddrDistrict = chkAddrDistrict;
	}

	public String getAddrDistrictName() {
		return addrDistrictName;
	}

	public void setAddrDistrictName(String addrDistrictName) {
		this.addrDistrictName = addrDistrictName;
	}

	public String getAddrDistrictCode() {
		return addrDistrictCode;
	}

	public void setAddrDistrictCode(String addrDistrictCode) {
		this.addrDistrictCode = addrDistrictCode;
	}

	public Integer getHitCount() {
		return hitCount;
	}

	public void setHitCount(Integer hitCount) {
		this.hitCount = hitCount;
	}

	public Date getLastHitTime() {
		return lastHitTime;
	}

	public void setLastHitTime(Date lastHitTime) {
		this.lastHitTime = lastHitTime;
	}
	public Date getNextAllowTime() {
		return nextAllowTime;
	}
	public void setNextAllowTime(Date nextAllowTime) {
		this.nextAllowTime = nextAllowTime;
	}
	public Date getAuditTime() {
		return auditTime;
	}

	public void setAuditTime(Date auditTime) {
		this.auditTime = auditTime;
	}

	public String getTotalDailyDate() {
		return totalDailyDate;
	}

	public void setTotalDailyDate(String totalDailyDate) {
		this.totalDailyDate = totalDailyDate;
	}

	public BigDecimal getTotalDailyAmount() {
		return totalDailyAmount;
	}

	public void setTotalDailyAmount(BigDecimal totalDailyAmount) {
		this.totalDailyAmount = totalDailyAmount;
	}

	public String getTotalMonthlyDate() {
		return totalMonthlyDate;
	}

	public void setTotalMonthlyDate(String totalMonthlyDate) {
		this.totalMonthlyDate = totalMonthlyDate;
	}

	public BigDecimal getTotalMonthlyAmount() {
		return totalMonthlyAmount;
	}

	public void setTotalMonthlyAmount(BigDecimal totalMonthlyAmount) {
		this.totalMonthlyAmount = totalMonthlyAmount;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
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
		return "MerchPoolBean{" +
				"deviceId='" + deviceId + '\'' +
				", mccCode='" + mccCode + '\'' +
				", mccName='" + mccName + '\'' +
				", merchStatus=" + merchStatus +
				", addrProvinceName='" + addrProvinceName + '\'' +
				", addrCityName='" + addrCityName + '\'' +
				", addrDistrictName='" + addrDistrictName + '\'' +
				", totalDailyAmount=" + totalDailyAmount +
				", totalMonthlyAmount=" + totalMonthlyAmount +
				", hitCount=" + hitCount +
				'}';
	}
}
