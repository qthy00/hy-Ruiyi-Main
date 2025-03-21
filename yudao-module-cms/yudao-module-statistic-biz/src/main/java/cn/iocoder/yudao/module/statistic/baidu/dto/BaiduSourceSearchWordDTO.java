
package cn.iocoder.yudao.module.statistic.baidu.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class BaiduSourceSearchWordDTO {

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
	 * 来源
	 */
	private String source;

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
