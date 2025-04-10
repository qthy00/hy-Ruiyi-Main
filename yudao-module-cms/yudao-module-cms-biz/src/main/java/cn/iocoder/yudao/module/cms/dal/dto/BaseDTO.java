package cn.iocoder.yudao.module.cms.dal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BaseDTO {

	@JsonIgnore
	private Long operator;
}
