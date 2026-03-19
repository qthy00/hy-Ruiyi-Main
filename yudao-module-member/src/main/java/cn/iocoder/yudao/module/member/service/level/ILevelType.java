package cn.iocoder.yudao.module.member.service.level;


import cn.iocoder.yudao.module.member.dal.dataobject.level.MemberLevelRecordDO;


/**
 * @author Lilia
 * @Description 会员等级类型
 * @date 2025/3/22 11:58
 **/
public interface ILevelType {
	
	String BEAN_PREFIX = "LevelType_";

	/**
	 * 等级类型唯一标识ID
	 * 
	 * @return
	 */
	String getId();
	
	/**
	 * 等级类型名称
	 */
	String getName();
	
	/**
	 * 升级处理逻辑，每提升一级都需要调用一次，一次升N级需要调用N次
	 */
	default void onLevelUp(MemberLevelRecordDO level) {
		
	}
}
