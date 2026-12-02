package com.linkpay.framework.service;

/**
 * 批量更新的接口
 *
 * @project framework
 * @author CHAN
 * @date 2024-5-15 上午10:09:49
 */
public interface BatchUpdateInter {

	/**
	 * 获取需要修改的实体名称
	 *
	 * @return
	 */
	public String memo();

	/**
	 * 获取实体对象的ID属性
	 *
	 * @param obj
	 * @return
	 */
	public int getId(Object obj) throws Exception;

	/**
	 * 给实体对象的ID属性赋值
	 *
	 * @param obj
	 * @param id
	 */
	public void setId(Object obj, int id) throws Exception;

	/**
	 * 获取实体对象的key
	 *
	 * @param obj
	 * @return
	 */
	public String getKey(Object obj);

}
