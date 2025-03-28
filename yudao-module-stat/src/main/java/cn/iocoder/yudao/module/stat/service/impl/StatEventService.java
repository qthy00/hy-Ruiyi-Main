package cn.iocoder.yudao.module.stat.service.impl;

import cn.iocoder.yudao.module.stat.core.IStatEventHandler;
import cn.iocoder.yudao.module.stat.core.StatEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/21 14:36
 **/
@Service
@RequiredArgsConstructor
public class StatEventService {

    private final Map<String, IStatEventHandler> eventHandlers;

    IStatEventHandler getStatEventHandler(String type) {
        return eventHandlers.get(IStatEventHandler.BEAN_PREFIX + type);
    }

    public void dealStatEvent(StatEvent event) {
        IStatEventHandler handler = getStatEventHandler(event.getType());
        if (Objects.isNull(handler)) {
            return;
        }
        handler.handle(event);
    }
}
