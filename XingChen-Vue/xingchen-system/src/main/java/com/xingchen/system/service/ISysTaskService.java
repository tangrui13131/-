package com.xingchen.system.service;

import java.util.List;
import com.xingchen.common.core.domain.entity.SysUser;
import com.xingchen.system.domain.SysTask;

/**
 * 任务派发Service接口
 * 
 * @author xingchen
 */
public interface ISysTaskService 
{
    /**
     * 查询任务列表
     * 
     * @param task 任务
     * @return 任务集合
     */
    public List<SysTask> selectTaskList(SysTask task);

    /**
     * 根据ID查询任务
     * 
     * @param id 任务主键
     * @return 任务
     */
    public SysTask selectTaskById(Long id);

    /**
     * 管理员派发任务
     * 
     * @param task 任务
     * @return 结果
     */
    public int insertTask(SysTask task);

    /**
     * 用户接受任务
     * 
     * @param id 任务主键
     * @return 结果
     */
    public int acceptTask(Long id);

    /**
     * 用户提交完成结果（进入待验收）
     * 
     * @param id 任务主键
     * @param finishResult 完成结果说明
     * @return 结果
     */
    public int finishTask(Long id, String finishResult);

    /**
     * 任务发起人验收通过
     * 
     * @param id 任务主键
     * @return 结果
     */
    public int approveTask(Long id);

    /**
     * 任务发起人驳回任务
     * 
     * @param id 任务主键
     * @param reason 驳回理由
     * @return 结果
     */
    public int rejectTask(Long id, String reason);

    /**
     * 任务发起人删除自己发布的已完成任务
     * 
     * @param id 任务主键
     * @return 结果
     */
    public int deleteTask(Long id);

    /**
     * 查询可派发的接收人候选列表（启用状态的用户）
     * 
     * @return 用户集合
     */
    public List<SysUser> selectUserOptions();
}
