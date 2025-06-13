package cn.iocoder.yudao.module.cms.listener.event;


import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;
import java.util.HashMap;
import java.util.Map;

@Getter
public class BeforeContentSaveEvent extends ApplicationEvent {
	
	@Serial
	private static final long serialVersionUID = 1L;
	
	private final IContent<?> content;

	private final Map<Long, CmsColumnDO> catalogMap;

	@Getter
    private final boolean add;
	
	public BeforeContentSaveEvent(Object source, IContent<?> content, boolean add, Map<Long, CmsColumnDO> catalogMap) {
		super(source);
		this.content = content;
		this.catalogMap = catalogMap;
		this.add = add;
	}

	public BeforeContentSaveEvent(Object source, IContent<?> content, boolean add) {
		super(source);
		this.content = content;
		this.add = add;
		this.catalogMap = new HashMap<>();
	}

}
