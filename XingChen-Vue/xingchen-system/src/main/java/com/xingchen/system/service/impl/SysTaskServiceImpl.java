package com.xingchen.system.service.impl;

import java.util.List;
import java.util.Set;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import com.xingchen.common.core.domain.entity.SysUser;
import com.xingchen.common.utils.DateUtils;
import com.xingchen.common.utils.SecurityUtils;
import com.xingchen.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.xingchen.system.domain.SysTask;
import com.xingchen.system.mapper.SysTaskAppealMapper;
import com.xingchen.system.mapper.SysTaskMapper;
import com.xingchen.system.mapper.SysUserMapper;
import com.xingchen.system.service.ISysTaskService;

/**
 * 任务派发Service业务层处理
 * 
 * @author xingchen
 */
@Service
public class SysTaskServiceImpl implements ISysTaskService
{
    @Autowired
    private SysTaskMapper taskMapper;

    @Autowired
    private SysTaskAppealMapper taskAppealMapper;

    @Autowired
    private SysUserMapper userMapper;

    /**
     * 查询任务列表
     * 管理员可查看全部任务，普通用户只能看到分配给自己的任务
     * 
     * @param task 任务
     * @return 任务集合
     */
    @Override
    public List<SysTask> selectTaskList(SysTask task)
    {
        if (!isAdmin())
        {
            task.setAssigneeId(SecurityUtils.getUserId());
        }
        return taskMapper.selectTaskList(task);
    }

    /**
     * 根据ID查询任务
     * 
     * @param id 任务主键
     * @return 任务
     */
    @Override
    public SysTask selectTaskById(Long id)
    {
        return taskMapper.selectTaskById(id);
    }

    /**
     * 管理员派发任务（非超级管理员只能派发给同部门用户）
     * 
     * @param task 任务
     * @return 结果
     */
    @Override
    public int insertTask(SysTask task)
    {
        if (!isSuperAdmin())
        {
            SysUser assignee = userMapper.selectUserById(task.getAssigneeId());
            Long myDeptId = SecurityUtils.getLoginUser().getUser().getDeptId();
            if (assignee == null || assignee.isAdmin() || !Objects.equals(assignee.getDeptId(), myDeptId))
            {
                throw new RuntimeException("只能派发给同部门的非管理员用户");
            }
        }
        task.setStatus("0");
        task.setCreatorId(SecurityUtils.getUserId());
        return taskMapper.insertTask(task);
    }

    /**
     * 用户接受任务
     * 
     * @param id 任务主键
     * @return 结果
     */
    @Override
    public int acceptTask(Long id)
    {
        SysTask task = taskMapper.selectTaskById(id);
        if (task == null || !"0".equals(task.getStatus()))
        {
            throw new RuntimeException("任务不存在或状态不正确");
        }
        if (!task.getAssigneeId().equals(SecurityUtils.getUserId()))
        {
            throw new RuntimeException("无权接受该任务");
        }
        task.setStatus("1");
        task.setAcceptTime(DateUtils.getNowDate());
        return taskMapper.updateTask(task);
    }

    /**
     * 用户提交完成结果（进入待验收）
     * 
     * @param id 任务主键
     * @param finishResult 完成结果说明
     * @return 结果
     */
    @Override
    public int finishTask(Long id, String finishResult)
    {
        if (StringUtils.isEmpty(finishResult))
        {
            throw new RuntimeException("完成结果不能为空");
        }
        SysTask task = taskMapper.selectTaskById(id);
        if (task == null || !"1".equals(task.getStatus()))
        {
            throw new RuntimeException("任务不存在或状态不正确");
        }
        if (!task.getAssigneeId().equals(SecurityUtils.getUserId()))
        {
            throw new RuntimeException("无权操作该任务");
        }
        task.setStatus("2");
        task.setFinishResult(finishResult);
        return taskMapper.updateTask(task);
    }

    /**
     * 任务发起人验收通过
     * 
     * @param id 任务主键
     * @return 结果
     */
    @Override
    public int approveTask(Long id)
    {
        SysTask task = taskMapper.selectTaskById(id);
        if (task == null || !"2".equals(task.getStatus()))
        {
            throw new RuntimeException("任务不存在或状态不正确");
        }
        if (!canVerify(task))
        {
            throw new RuntimeException("只有任务发起人才能验收该任务");
        }
        task.setStatus("3");
        task.setFinishTime(DateUtils.getNowDate());
        task.setRejectReason(null);
        return taskMapper.updateTask(task);
    }

    /**
     * 任务发起人驳回任务
     * 
     * @param id 任务主键
     * @param reason 驳回理由
     * @return 结果
     */
    @Override
    public int rejectTask(Long id, String reason)
    {
        if (StringUtils.isEmpty(reason))
        {
            throw new RuntimeException("驳回理由不能为空");
        }
        SysTask task = taskMapper.selectTaskById(id);
        if (task == null || !"2".equals(task.getStatus()))
        {
            throw new RuntimeException("任务不存在或状态不正确");
        }
        if (!canVerify(task))
        {
            throw new RuntimeException("只有任务发起人才能驳回该任务");
        }
        task.setStatus("1");
        task.setRejectReason(reason);
        return taskMapper.updateTask(task);
    }

    /**
     * 当前用户是否可验收该任务（任务发起人或超级管理员）
     */
    private boolean canVerify(SysTask task)
    {
        return isSuperAdmin() || Objects.equals(task.getCreatorId(), SecurityUtils.getUserId());
    }

    /**
     * 任务发起人删除自己发布的已完成任务（连带删除该任务的申诉记录）
     * 
     * @param id 任务主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteTask(Long id)
    {
        SysTask task = taskMapper.selectTaskById(id);
        if (task == null)
        {
            throw new RuntimeException("任务不存在");
        }
        if (!Objects.equals(task.getCreatorId(), SecurityUtils.getUserId()) && !isSuperAdmin())
        {
            throw new RuntimeException("只能删除自己发布的任务");
        }
        if (!"3".equals(task.getStatus()))
        {
            throw new RuntimeException("只能删除已完成的任务");
        }
        taskAppealMapper.deleteTaskAppealByTaskId(id);
        return taskMapper.deleteTaskById(id);
    }

    /**
     * 查询可派发的接收人候选列表（非超级管理员只能看到同部门用户）
     * 
     * @return 用户集合
     */
    @Override
    public List<SysUser> selectUserOptions()
    {
        Long deptId = null;
        if (!isSuperAdmin())
        {
            deptId = SecurityUtils.getLoginUser().getUser().getDeptId();
        }
        return taskMapper.selectAssigneeOptions(deptId);
    }

    /**
     * 是否管理员（超级管理员拥有 *:*:* 通配权限，或拥有派发任务权限）
     */
    private boolean isAdmin()
    {
        Set<String> permissions = SecurityUtils.getLoginUser().getPermissions();
        return permissions.contains("*:*:*") || permissions.contains("hr:task:add");
    }

    /**
     * 是否超级管理员（仅拥有 *:*:* 通配权限的 admin；小组长等角色不在此列）
     */
    private boolean isSuperAdmin()
    {
        return SecurityUtils.getLoginUser().getPermissions().contains("*:*:*");
    }
}
