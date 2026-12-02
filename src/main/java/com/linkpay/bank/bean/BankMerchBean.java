package com.linkpay.bank.bean;

import com.linkpay.framework.bean.AbstractBean;

/**
 * @项目: pay_core
 * @说明: 银行卡商户的实体<br/>
 * @作者: CHAN
 * @时间: 2024-05-19 14:40:19
 */
public class BankMerchBean extends AbstractBean {
	/**
	 * 自增ID
	 */
	private int id;
	/**
	 * 支持的交易类型
	 */
	private String transType;
	/**
	 * 通道是否激活（0不激活 1激活）
	 */
	private int isActive;
	/**
	 * 通道状态（0不可用 1可用）
	 */
	private int channelStatus;
	/**
	 * 渠道代码
	 */
	private String channelCode;
	/**
	 * 渠道名称
	 */
	private String channelName;

	/**
	 * 商户模式
	 */
	private int merchMode;
	/**
	 * 渠道设备ID
	 */
	private String deviceId;

	/**
	 * 用户名称
	 */
	private String username;

	/**
	 * 密码
	 */
	private String password;

	/**
	 * 渠道商户号
	 */
	private String channelMerchno;
	/**
	 * 渠道商户名称
	 */
	private String channelMerchName;
	/**
	 * 渠道终端号
	 */
	private String channelTermno;


	/**
	 * 省份名称
	 */
	private String addrProvinceName;

	/**
	 * 省份代码
	 */
	private String addrProvinceCode;

	/**
	 * 城市名称
	 */
	private String addrCityName;

	/**
	 * 城市代码
	 */
	private String addrCityCode;

	/**
	 * 地区名称
	 */
	private String addrDistrictName;

	/**
	 * 地区代码
	 */
	private String addrDistrictCode;

	/**
	 * 地址信息
	 */
	private String addrInfo;

	/**
	 * 开户单号
	 */
	private String orderno;
	/**
	 * 状态<br/>
	 * 1-已创建<br/>
	 * 2-审核中<br/>
	 * 3-审核拒绝<br/>
	 * 4-已开通<br/>
	 * 5-已冻结<br/>
	 * 6-已销户
	 */
	private int status;
	/**
	 * 平台机构号
	 */
	private String platformBranchno;
	/**
	 * 平台商户号
	 */
	private String platformMerchno;
	/**
	 * 平台商户名称
	 */
	private String platformMerchName;
	/**
	 * 平台终端号
	 */
	private String platformTermno;
	/**
	 * 结算类型<br/>
	 * 1-T+1<br/>
	 * 2-T+0
	 */
	private String settleType;
	/**
	 * 备注
	 */
	private String remark;
	/**
	 * 创建时间
	 */
	private String addTime;

	/**
	 * qr_mid
	 * @return
	 */

	private String qrMid;

	/**
	 * qr_extend_json
	 * @return
	 */
	private String qrExtendJson;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}


	public String getTransType() {
		return transType;
	}

	public void setTransType(String transType) {
		this.transType = transType;
	}

	public int getIsActive() {
		return isActive;
	}

	public void setIsActivte(int isActivte) {
		this.isActive = isActivte;
	}

	public int getChannelStatus() {
		return channelStatus;
	}

	public void setChannelStatus(int channelStatus) {
		this.channelStatus = channelStatus;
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

	public int getMerchMode() {
		return merchMode;
	}
	public void setMerchMode(int merchMode) {
		this.merchMode = merchMode;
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

	public String getChannelMerchno() {
		return channelMerchno;
	}

	public void setChannelMerchno(String channelMerchno) {
		this.channelMerchno = channelMerchno;
	}

	public String getChannelMerchName() {
		return channelMerchName;
	}

	public void setChannelMerchName(String channelMerchName) {
		this.channelMerchName = channelMerchName;
	}

	public String getChannelTermno() {
		return channelTermno;
	}

	public void setChannelTermno(String channelTermno) {
		this.channelTermno = channelTermno;
	}

	public String getOrderno() {
		return orderno;
	}

	public void setOrderno(String orderno) {
		this.orderno = orderno;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public String getPlatformBranchno() {
		return platformBranchno;
	}

	public void setPlatformBranchno(String platformBranchno) {
		this.platformBranchno = platformBranchno;
	}

	public String getPlatformMerchno() {
		return platformMerchno;
	}

	public void setPlatformMerchno(String platformMerchno) {
		this.platformMerchno = platformMerchno;
	}

	public String getPlatformMerchName() {
		return platformMerchName;
	}

	public void setPlatformMerchName(String platformMerchName) {
		this.platformMerchName = platformMerchName;
	}

	public String getPlatformTermno() {
		return platformTermno;
	}

	public void setPlatformTermno(String platformTermno) {
		this.platformTermno = platformTermno;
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

	public String getAddrInfo() {
		return addrInfo;
	}

	public void setAddrInfo(String addrInfo) {
		this.addrInfo = addrInfo;
	}

	public String getSettleType() {
		return settleType;
	}

	public void setSettleType(String settleType) {
		this.settleType = settleType;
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

	public String getQrMid() {
		return qrMid;
	}

	public void setQrMid(String qrMid) {
		this.qrMid = qrMid;
	}

	public String getQrExtendJson() {
		return qrExtendJson;
	}

	public void setQrExtendJson(String qrExtendJson) {
		this.qrExtendJson = qrExtendJson;
	}
}
