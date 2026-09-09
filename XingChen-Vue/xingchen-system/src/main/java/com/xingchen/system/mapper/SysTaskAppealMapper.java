package com.xingchen.system.mapper;

import java.util.List;
import com.xingchen.system.domain.SysTaskAppeal;

/**
 * 任务申诉Mapper接口
 * 
 * @author xingchen
 */
public interface SysTaskAppealMapper 
{
    /**
     * 查询任务申诉列表
     * 
     * @param sysTaskAppeal 任务申诉
     * @return 任务申诉集合
     */
    public List<SysTaskAppeal> selectTaskAppealList(SysTaskAppeal sysTaskAppeal);

    /**
     * 查询任务申诉
     * 
     * @param id 任务申诉主键
     * @return 任务申诉
     */
    public SysTaskAppeal selectTaskAppealById(Long id);

    /**
     * 新增任务申诉
     * 
     * @param sysTaskAppeal 任务申诉
     * @return 结果
     */
    public int insertTaskAppeal(SysTaskAppeal sysTaskAppeal);

    /**
     * 修改任务申诉
     * 
     * @param sysTaskAppeal 任务申诉
     * @return 结果
     */
    public int updateTaskAppeal(SysTaskAppeal sysTaskAppeal);

    /**
     * 按任务ID删除申诉记录
     * 
     * @param taskId 任务ID
     * @return 结果
     */
    public int deleteTaskAppealByTaskId(Long taskId);
}
