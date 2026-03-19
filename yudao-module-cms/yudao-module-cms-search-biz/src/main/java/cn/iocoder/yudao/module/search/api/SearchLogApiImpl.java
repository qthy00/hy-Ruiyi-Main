package cn.iocoder.yudao.module.search.api;

import cn.iocoder.yudao.module.search.service.log.SearchLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/7 10:01
 **/
@Service
@RequiredArgsConstructor
public class SearchLogApiImpl implements SearchLogApi{


    private final SearchLogService logService;


    @Override
    public void addSearchLog(String source, String query) {
        logService.addSearchLog(source, query);
    }
}
