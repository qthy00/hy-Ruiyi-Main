package cn.iocoder.yudao.module.member.service.level;

import cn.iocoder.yudao.module.member.dal.dataobject.level.MemberLevelDO;
import cn.iocoder.yudao.module.member.dal.dataobject.level.MemberLevelRecordDO;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author Lilia
 * @Description 等级管理器
 * @date 2025/3/22 11:57
 **/
@Getter
@Setter
public class LevelManager {

	/**
	 * 等级类型
	 */
	private ILevelType levelType;

	/**
	 * 按等级所需经验值降序列表
	 */
	private Map<Integer, MemberLevelDO> levelConfigs;

	/**
	 * 最低等级
	 */
	private MemberLevelDO firstLevelConfig;

	/**
	 * 最高等级
	 */
	private MemberLevelDO lastLevelConfig;

	private ReentrantLock lock = new ReentrantLock();
	
	public void resetLevelConfigs(Map<Integer, MemberLevelDO> levelConfigs) {
		lock.lock();
		try {
			this.levelConfigs = levelConfigs;
			this.firstLevelConfig = levelConfigs.get(0);
			this.lastLevelConfig = levelConfigs.get(levelConfigs.size() - 1);
		} finally {
			lock.unlock();
		}
	}

	/**
	 * 会员等级经验值变更
	 * 
	 * @param level
	 * @param exp
	 */
	public void addExp(MemberLevelRecordDO level, long exp) {
		if (exp == 0) {
			return;
		}
		level.setUserExperience(level.getUserExperience() + exp);
		checkLevelUp(level);
	}

	private void checkLevelUp(MemberLevelRecordDO level) {
		while (true) {
			MemberLevelDO curLvConfig = this.levelConfigs.get(level.getLevel());
			if (!isMaxLevel(level.getLevel()) && level.getUserExperience() >= curLvConfig.getExperience()) {
				long remainExp = level.getUserExperience() - curLvConfig.getExperience();
				level.setUserExperience(Math.max(remainExp, 0));
				int nextLevel = this.getNextLevel(level.getLevel());
				level.setLevel(nextLevel);
			} else {
				break;
			}
			this.levelType.onLevelUp(level);
		}
	}

	private int getNextLevel(int level) {
		int nextLevel = level + 1;
		while (nextLevel < this.lastLevelConfig.getLevel() && this.levelConfigs.get(nextLevel) == null) {
			nextLevel++;
		}
		return nextLevel;
	}

	private boolean isMaxLevel(int level) {
		return this.lastLevelConfig.getLevel().intValue() == level;
	}
}