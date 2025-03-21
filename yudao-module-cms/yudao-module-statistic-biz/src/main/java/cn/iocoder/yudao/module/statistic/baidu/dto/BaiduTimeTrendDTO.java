
package cn.iocoder.yudao.module.statistic.baidu.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class BaiduTimeTrendDTO {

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
	 * 时间粒度
	 */
	@NotEmpty(message = "时间粒度不能为空")
	private String gran;
	
	/**
	 * 来源
	 */
	private String source;
	
	/**
	 * 设备类型
	 */
	private String deviceType;
	
	/**
	 * 区域
	 */
	private String area;
	
	/**
	 * 访客类型
	 */
	private String visitor;
}
