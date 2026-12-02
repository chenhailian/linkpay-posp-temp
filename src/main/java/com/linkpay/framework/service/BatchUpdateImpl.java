package com.linkpay.framework.service;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.linkpay.framework.util.StrUtil;

/**
 * 批量更新数据
 *
 * @project framework
 * @author CHAN
 * @date 2024-5-15 下午3:50:39
 */
public abstract class BatchUpdateImpl implements BatchUpdateInter {

	/**
	 * 需要批量更新的对象名称
	 */
	private String memo;

	/**
	 * 构造方法
	 */
	public BatchUpdateImpl(String memo) {
		this.memo = memo;
	}

	@Override
	public String memo() {
		return memo;
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public int getId(Object obj) throws Exception {
		Class clazz = obj.getClass();
		Method method = clazz.getMethod("getId");
		return (Integer) method.invoke(obj);
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void setId(Object obj, int id) throws Exception {
		Class clazz = obj.getClass();
		Method method = clazz.getMethod("setId", int.class);
		method.invoke(obj, id);
	}

	/**
	 * 判断2个费率集合的内容是否一致
	 * @param list1
	 * @param list2
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public boolean isUpdate(List list1, List list2){
		/**  判断集合内的数量是否一致  **/
		if(list1 == null || list1.size() == 0){
			if(list2 == null || list2.size() == 0){
				return false;
			}else{
				return true;
			}
		}else{
			if(list2 == null || list2.size() == 0){
				return true;
			}else{
				if(list1.size() != list2.size()){
					return true;
				}
			}
		}

		/**  List集合转Map集合，便于比较  **/
		Map<String, String> map1 = new HashMap<String, String>();
		for(Object bean : list1){
			String key = getKey(bean);
			String value = getValue(bean);
			map1.put(key, value);
		}
		Map<String, String> map2 = new HashMap<String, String>();
		for(Object bean : list2){
			String key = getKey(bean);
			String value = getValue(bean);
			map2.put(key, value);
		}

		/**  以第1个集合为标准，判断其元素在第2个集合中是否存在，且是否一致  **/
		Set<String> set1 = map1.keySet();
		Iterator<String> it1 = set1.iterator();
		while(it1.hasNext()){
			String key = it1.next();
			String value1 = map1.get(key);
			String value2 = map2.get(key);
			if(StrUtil.isEmpty(value1)){
				if(StrUtil.isEmpty(value2)){
					continue;
				}else{
					return true;
				}
			}else{
				if(StrUtil.isEmpty(value2)){
					return true;
				}else{
					if(value1.equals(value2)){
						continue;
					}else{
						return true;
					}
				}
			}
		}

		/**  以第2个集合为标准，判断其元素在第1个集合中是否存在，且是否一致  **/
		Set<String> set2 = map2.keySet();
		Iterator<String> it2 = set2.iterator();
		while(it2.hasNext()){
			String key = it2.next();
			String value1 = map1.get(key);
			String value2 = map2.get(key);
			if(StrUtil.isEmpty(value1)){
				if(StrUtil.isEmpty(value2)){
					continue;
				}else{
					return true;
				}
			}else{
				if(StrUtil.isEmpty(value2)){
					return true;
				}else{
					if(value1.equals(value2)){
						continue;
					}else{
						return true;
					}
				}
			}
		}
		return false;
	}

	/**
	 * 如果需要调用集合比较方法，则该方法必须实现
	 * @see #isUpdate(List, List)
	 * @param obj
	 * @return
	 */
	public String getValue(Object obj){
		return null;
	}
}
