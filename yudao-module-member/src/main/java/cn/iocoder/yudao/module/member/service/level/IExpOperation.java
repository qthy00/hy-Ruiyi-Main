package cn.iocoder.yudao.module.member.service.level;


/**
 * @author Lilia
 * @Description 等级经验变更操作项，经验值只增不减
 * @date 2025/3/22 11:57
 **/
public interface IExpOperation {
	
	String BEAN_PREFIX = "ExpOperation_";

	/**
	 * 唯一标识ID
	 */
	String getId();
	
	/**
	 * 操作项名称
	 */
	String getName();
}
