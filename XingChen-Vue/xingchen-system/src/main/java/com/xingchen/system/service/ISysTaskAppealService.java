package com.xingchen.system.service;

import java.util.List;
import com.xingchen.system.domain.SysTaskAppeal;

/**
 * 任务申诉Service接口
 * 
 * @author xingchen
 */
public interface ISysTaskAppealService 
{
    /**
     * 查询任务申诉列表
     * 
     * @param taskAppeal 任务申诉
     * @return 任务申诉集合
     */
    public List<SysTaskAppeal> selectTaskAppealList(SysTaskAppeal taskAppeal);

    /**
     * 根据ID查询任务申诉
     * 
     * @param id 任务申诉主键
     * @return 任务申诉
     */
    public SysTaskAppeal selectTaskAppealById(Long id);

    /**
     * 用户提交申诉/提问
     * 
     * @param taskAppeal 任务申诉
     * @return 结果
     */
    public int insertTaskAppeal(SysTaskAppeal taskAppeal);

    /**
     * 管理员回复申诉
     * 
     * @param id 任务申诉主键
     * @param reply 回复内容
     * @return 结果
     */
    public int replyTaskAppeal(Long id, String reply);
}
