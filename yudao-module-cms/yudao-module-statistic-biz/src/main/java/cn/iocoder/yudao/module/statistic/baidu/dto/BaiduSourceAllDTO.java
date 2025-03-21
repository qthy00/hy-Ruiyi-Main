
package cn.iocoder.yudao.module.statistic.baidu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class BaiduSourceAllDTO {

	/**
	 * 站点ID
	 */
	@NotNull(message = "百度站点ID不能为空")
	private Long siteId;
	
	/**
	 * 开始时间
	 */
	@NotNull(message = "开始时间不能为空")
	private LocalDateTime startDate;
	
	/**
	 * 结束时间
	 */
	@NotNull(message = "结束时间不能为空")
	private LocalDateTime endDate;
	
	/**
	 * 指标
	 */
	private List<String> metrics;

	/**
	 * type = 按来源分类
	 * site = 按来源网站
	 */
	private String viewType;

	/**
	 * 设备类型
	 * pc = 计算机
	 * mobile = 移动设备
	 */
	private String clientDevice;

	/**
	 * 访客类型
	 * new = 新访客
	 * old = 老访客
	 */
	private String visitor;
}
