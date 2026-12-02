package com.linkpay.actor.channel;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.List;

import com.linkpay.framework.util.Config;
import com.linkpay.framework.util.StrUtil;
import com.linkpay.trans.MerchModeEnum;
import com.linkpay.util.KitUtil;
import org.jpos.transaction.Context;

import com.linkpay.actor.AbstractActor;
import com.linkpay.bank.bean.BankChannelBean;
import com.linkpay.bank.bean.BankMerchBean;
import com.linkpay.bank.bean.BankTransBean;
import com.linkpay.bank.service.BankChannelService;
import com.linkpay.bank.service.BankMerchService;
import com.linkpay.bank.service.BankTransService;
import com.linkpay.framework.util.I18nUtil;
import com.linkpay.merchpool.MerchPoolHandle;
import com.linkpay.merchpool.bean.MerchPoolBean;
import com.linkpay.term.bean.TermInfoBean;
import com.linkpay.type.Type;
import com.linkpay.util.ContextUtil;

/**
 * 查找交易路由
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2024-9-3 下午1:42:32
 */
public class ChannelQueryActor extends AbstractActor {

	/**
	 * 渠道商户的业务处理层
	 */
	private BankMerchService merchService = new BankMerchService(logger);
	/**
	 * 交易信息的业务处理层
	 */
	protected BankTransService transService = new BankTransService(logger);
	/**
	 * 渠道信息的业务处理层
	 */
	private BankChannelService channelService = new BankChannelService(logger);
	/**
	 * 商户池处理类
	 */
	private MerchPoolHandle merchPoolHandle = new MerchPoolHandle(logger, cfg);

	@Override
	public int prepare(long id, Serializable serializable) {
		Context context = (Context) serializable;
		Type type = ContextUtil.getPosMsgType(context);
		try {
			if (type.isSale() || type.isVoid() || type.isRefund()) {//刷卡和扫码交易才需要查询路由
				return queryByFirst(context);
			}else{
				//冲正和其他交易只需要查找原交易路由即可
				return queryByOrial(context);
			}
		} catch (Exception e) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("channel.query.failed"));
			logger.error("渠道信息查询失败", e);
			return ABORTED | NO_JOIN;
		}
	}

	/**
	 * 电子签名和查询交易的路由<br/>
	 * 1.用于刷卡的电子签名和电子小票<br/>
	 * 2.用于聚合支付查询<br/>
	 * @param context
	 * @return
	 * @throws SQLException
	 */
	private int queryByOrial(Context context) throws SQLException{
		BankTransBean trans = ContextUtil.getOrialTrans(context);
		BankChannelBean channel = channelService.getByChannelCode(trans.getChannelCode());
		ContextUtil.putChannelInfo(context, channel);
		BankMerchBean merch = merchService.getByChannelTermno(trans.getChannelMerchno(), trans.getChannelTermno());
		ContextUtil.putChannelMerch(context, merch);
		ContextUtil.putEnvParams(context, merch.getDeviceId(), merch.getUsername(), merch.getPassword());
		return PREPARED | NO_JOIN;
	}

	/**
	 * 首笔交易的路由查询<br/>
	 * 用于刷卡消费和聚合支付的消费
	 * @param context
	 * @return
	 * @throws SQLException
	 */
	private int queryByFirst(Context context) throws SQLException{
		/**  查找渠道商户信息  **/
		TermInfoBean term = ContextUtil.getPlatformTerm(context);
		BankTransBean trans = ContextUtil.getTrans(context);

		String deviceId = null;
		String userName = null;
		String password = null;
		String mccCode = null;
		String channelMerchno = null;
		String channelTermno = null;

		String merchno = term.getMerchno();
		String termno = term.getTermno();
		List<BankMerchBean> merchList = merchService.listByPlatformTermno(merchno, termno);
		int merchCount = merchList.size();
		if (merchCount == 0) {
			logger.error("Can Not Find Channel Information");
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("merchant.not.activated"));
			return ABORTED | NO_JOIN;
		} else if (merchCount > 1) {
			logger.error("Find Channel Number[" + merchCount + "]");
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("merchant.multiple.found"));
			return ABORTED | NO_JOIN;
		}
		BankMerchBean merch = merchList.get(0);
		logger.info("Channel:" + merch.getChannelCode() + " Merch Name: " + merch.getChannelMerchName());
		ContextUtil.putChannelMerch(context, merch);

		/**  查找渠道信息  **/
		String channelCode = merch.getChannelCode();
		BankChannelBean channel = channelService.getByChannelCode(channelCode);
		if (channel == null) {
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("channel.invalid"));
			return ABORTED | NO_JOIN;
		}
		ContextUtil.putChannelInfo(context, channel);

		// 商户池调用：判断是否启用商户池功能
		boolean isRealMerch = MerchModeEnum.L2_MERCH.getCode() == merch.getMerchMode();
		ContextUtil.putRealMerchMode(context, merch.getMerchMode());
		if(isRealMerch && !Config.chkIfMerchPoolEnable()){
			logger.info("Real Merch Mode, No Merch Pool");
			/**  如果存在消费订单，则保存路由信息  **/
			channelMerchno = merch.getChannelMerchno();
			channelTermno = merch.getChannelTermno();
			deviceId = merch.getDeviceId();
			userName = merch.getUsername();
			password = merch.getPassword();
			mccCode = trans.getMccCode();
		}else{
			logger.error("Not a Real Merch Mode");
			if(!Config.chkIfMerchPoolEnable()){
				ContextUtil.putRespInfo(context, "ZZ", I18nUtil.getMessage("response.system.error"));
				return ABORTED | NO_JOIN;
			}
			logger.info("Enable Merch Pool, Auto Starting");
			// 从context中获取地址信息（省份、城市、区）
			String provinceCode = merch.getAddrProvinceCode();
			String cityCode = merch.getAddrCityCode();
			String districtCode = merch.getAddrDistrictCode();

//			provinceCode = "440000";
//			cityCode = "440300";
//			districtCode = "440305";
//			trans.setCardno("6225880000001234");
//			trans.setAmount(new BigDecimal(4000.00));
//			trans.setTransDate("2026-01-22");
//			trans.setTransTime("19:10:10");

			// 调用商户池匹配函数
			MerchPoolBean poolMerch = merchPoolHandle.getMerchFromPool(context, merch, trans,
					provinceCode, cityCode, districtCode);

			if (poolMerch != null) {
				logger.info("Merch Pool Hit Successful " +
						"DeviceId: " + poolMerch.getDeviceId()
						+ " username: " + poolMerch.getUsername()
						+ " password: " + poolMerch.getPassword());
				// 更新交易信息的mccCode
				trans.setMccCode(poolMerch.getMccCode());
				// 更新商户池命中信息
				merchPoolHandle.updateHitCount(poolMerch.getDeviceId());
			} else {
				logger.error("Merch Pool Hit Failed");
				return ABORTED | NO_JOIN;
			}

			deviceId = poolMerch.getDeviceId();
			userName = poolMerch.getUsername();
			password = poolMerch.getPassword();
			mccCode = poolMerch.getMccCode();

			String serialno = term.getSerialno();
			String remark = channel.getRemark();

//			if(KitUtil.chkIfSNInMockList(serialno, remark)){
//				logger.info("==========DEMO Transaction======");// for dev environment
//			}


		}
		if(StrUtil.isEmpty(deviceId) || StrUtil.isEmpty(userName) || StrUtil.isEmpty(password)){
			logger.error("DeviceId userName password is null or empty");
			ContextUtil.putRespInfo(context, cfg, I18nUtil.getMessage("response.system.error"));
			return ABORTED | NO_JOIN;
		}

		ContextUtil.putEnvParams(context, deviceId, userName, password);



		transService.updateChannelRoute(trans.getId(), channelCode, channel.getChannelName(), deviceId, userName, password,
				mccCode, merch.getMerchMode(), channelMerchno, channelTermno);
		return PREPARED | NO_JOIN;
	}
}
