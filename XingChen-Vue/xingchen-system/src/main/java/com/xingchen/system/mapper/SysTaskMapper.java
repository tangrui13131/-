package com.xingchen.system.mapper;

import java.util.List;
import com.xingchen.common.core.domain.entity.SysUser;
import com.xingchen.system.domain.SysTask;

/**
 * 任务派发Mapper接口
 * 
 * @author xingchen
 */
public interface SysTaskMapper 
{
    /**
     * 查询任务列表
     * 
     * @param sysTask 任务
     * @return 任务集合
     */
    public List<SysTask> selectTaskList(SysTask sysTask);

    /**
     * 查询任务
     * 
     * @param id 任务主键
     * @return 任务
     */
    public SysTask selectTaskById(Long id);

    /**
     * 新增任务
     * 
     * @param sysTask 任务
     * @return 结果
     */
    public int insertTask(SysTask sysTask);

    /**
     * 修改任务
     * 
     * @param sysTask 任务
     * @return 结果
     */
    public int updateTask(SysTask sysTask);

    /**
     * 删除任务
     * 
     * @param id 任务主键
     * @return 结果
     */
    public int deleteTaskById(Long id);

    /**
     * 查询可派发的接收人候选列表（启用状态用户，可限定同部门，deptId 为空时查全部）
     * 
     * @param deptId 部门ID
     * @return 用户集合
     */
    public List<SysUser> selectAssigneeOptions(Long deptId);
}
