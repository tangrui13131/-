package com.xingchen.system.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import com.xingchen.common.utils.DateUtils;
import com.xingchen.common.utils.SecurityUtils;
import com.xingchen.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xingchen.system.domain.SysTask;
import com.xingchen.system.domain.SysTaskAppeal;
import com.xingchen.system.mapper.SysTaskAppealMapper;
import com.xingchen.system.mapper.SysTaskMapper;
import com.xingchen.system.service.ISysTaskAppealService;

/**
 * 任务申诉Service业务层处理
 * 
 * @author xingchen
 */
@Service
public class SysTaskAppealServiceImpl implements ISysTaskAppealService
{
    @Autowired
    private SysTaskAppealMapper taskAppealMapper;

    @Autowired
    private SysTaskMapper taskMapper;

    /**
     * 查询任务申诉列表
     * 超级管理员可查看全部申诉；其他用户只能看到自己提交的申诉和自己派发任务的申诉（谁派发向谁申诉）
     * 
     * @param taskAppeal 任务申诉
     * @return 任务申诉集合
     */
    @Override
    public List<SysTaskAppeal> selectTaskAppealList(SysTaskAppeal taskAppeal)
    {
        if (!isSuperAdmin())
        {
            taskAppeal.setScopeUserId(SecurityUtils.getUserId());
        }
        return taskAppealMapper.selectTaskAppealList(taskAppeal);
    }

    /**
     * 根据ID查询任务申诉
     * 
     * @param id 任务申诉主键
     * @return 任务申诉
     */
    @Override
    public SysTaskAppeal selectTaskAppealById(Long id)
    {
        return taskAppealMapper.selectTaskAppealById(id);
    }

    /**
     * 用户提交申诉/提问（仅限分配给自己的任务）
     * 
     * @param taskAppeal 任务申诉
     * @return 结果
     */
    @Override
    public int insertTaskAppeal(SysTaskAppeal taskAppeal)
    {
        SysTask task = taskMapper.selectTaskById(taskAppeal.getTaskId());
        if (task == null)
        {
            throw new RuntimeException("任务不存在");
        }
        if (!task.getAssigneeId().equals(SecurityUtils.getUserId()))
        {
            throw new RuntimeException("只能对分配给自己的任务发起申诉");
        }
        taskAppeal.setStatus("0");
        taskAppeal.setUserId(SecurityUtils.getUserId());
        return taskAppealMapper.insertTaskAppeal(taskAppeal);
    }

    /**
     * 回复申诉（谁派发谁受理；超级管理员可兜底回复任意申诉）
     * 
     * @param id 任务申诉主键
     * @param reply 回复内容
     * @return 结果
     */
    @Override
    public int replyTaskAppeal(Long id, String reply)
    {
        SysTaskAppeal taskAppeal = taskAppealMapper.selectTaskAppealById(id);
        if (taskAppeal == null || !"0".equals(taskAppeal.getStatus()))
        {
            throw new RuntimeException("申诉不存在或已回复");
        }
        if (StringUtils.isEmpty(reply))
        {
            throw new RuntimeException("回复内容不能为空");
        }
        if (!isSuperAdmin())
        {
            SysTask task = taskMapper.selectTaskById(taskAppeal.getTaskId());
            if (task == null || !Objects.equals(task.getCreatorId(), SecurityUtils.getUserId()))
            {
                throw new RuntimeException("只能回复自己派发任务的申诉");
            }
        }
        taskAppeal.setStatus("1");
        taskAppeal.setReply(reply);
        taskAppeal.setReplyTime(DateUtils.getNowDate());
        taskAppeal.setReplierId(SecurityUtils.getUserId());
        return taskAppealMapper.updateTaskAppeal(taskAppeal);
    }

    /**
     * 是否超级管理员（仅 *:*:* 通配权限；小组长等角色不在此列）
     */
    private boolean isSuperAdmin()
    {
        return SecurityUtils.getLoginUser().getPermissions().contains("*:*:*");
    }
}
