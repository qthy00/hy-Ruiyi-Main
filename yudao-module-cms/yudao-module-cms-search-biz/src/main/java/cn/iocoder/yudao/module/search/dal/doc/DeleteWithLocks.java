package cn.iocoder.yudao.module.search.dal.doc;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description 待删除内容与关联锁的封装类
 * @date 2025/11/5 15:37
 **/
@Data
@AllArgsConstructor
public class DeleteWithLocks {
    // 待删除的contentId列表
    private List<Long> contentIds;
    // 这些contentId对应的锁Key列表（包括分组锁、保留项锁、删除项锁）
    private List<String> lockKeys;
}
