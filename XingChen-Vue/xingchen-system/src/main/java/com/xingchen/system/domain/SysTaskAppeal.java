package com.xingchen.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xingchen.common.annotation.Excel;
import com.xingchen.common.core.domain.BaseEntity;

/**
 * 任务申诉对象 sys_task_appeal
 * 
 * @author xingchen
 */
public class SysTaskAppeal extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 申诉ID */
    private Long id;

    /** 关联任务ID */
    @Excel(name = "任务ID")
    private Long taskId;

    /** 申诉人ID */
    @Excel(name = "申诉人ID")
    private Long userId;

    /** 类型（1申诉 2提问） */
    @Excel(name = "类型", readConverterExp = "1=申诉,2=提问")
    private String appealType;

    /** 申诉/提问内容 */
    @Excel(name = "内容")
    private String content;

    /** 管理员回复 */
    @Excel(name = "回复")
    private String reply;

    /** 处理状态（0待回复 1已回复） */
    @Excel(name = "处理状态", readConverterExp = "0=待回复,1=已回复")
    private String status;

    /** 回复时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "回复时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date replyTime;

    /** 回复人ID */
    private Long replierId;

    /** 任务标题（关联查询） */
    @Excel(name = "任务标题")
    private String taskTitle;

    /** 申诉人昵称（关联查询） */
    @Excel(name = "申诉人")
    private String userName;

    /** 任务派发人ID（关联查询） */
    private Long creatorId;

    /** 任务派发人昵称（关联查询） */
    @Excel(name = "派发人")
    private String creatorName;

    /** 查询可见范围参数（传当前用户ID时：可见自己提交的或自己派发任务的申诉） */
    private Long scopeUserId;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public Long getTaskId()
    {
        return taskId;
    }
    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getUserId()
    {
        return userId;
    }
    public void setAppealType(String appealType)
    {
        this.appealType = appealType;
    }

    public String getAppealType()
    {
        return appealType;
    }
    public void setContent(String content)
    {
        this.content = content;
    }

    public String getContent()
    {
        return content;
    }
    public void setReply(String reply)
    {
        this.reply = reply;
    }

    public String getReply()
    {
        return reply;
    }
    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }
    public void setReplyTime(Date replyTime)
    {
        this.replyTime = replyTime;
    }

    public Date getReplyTime()
    {
        return replyTime;
    }
    public void setReplierId(Long replierId)
    {
        this.replierId = replierId;
    }

    public Long getReplierId()
    {
        return replierId;
    }
    public void setTaskTitle(String taskTitle)
    {
        this.taskTitle = taskTitle;
    }

    public String getTaskTitle()
    {
        return taskTitle;
    }
    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getUserName()
    {
        return userName;
    }
    public void setCreatorId(Long creatorId)
    {
        this.creatorId = creatorId;
    }

    public Long getCreatorId()
    {
        return creatorId;
    }
    public void setCreatorName(String creatorName)
    {
        this.creatorName = creatorName;
    }

    public String getCreatorName()
    {
        return creatorName;
    }
    public void setScopeUserId(Long scopeUserId)
    {
        this.scopeUserId = scopeUserId;
    }

    public Long getScopeUserId()
    {
        return scopeUserId;
    }

    @Override
    public String toString() {
        return "SysTaskAppeal{" +
            "id=" + id +
            ", taskId=" + taskId +
            ", userId=" + userId +
            ", appealType='" + appealType + '\'' +
            ", content='" + content + '\'' +
            ", reply='" + reply + '\'' +
            ", status='" + status + '\'' +
            ", replyTime=" + replyTime +
            ", replierId=" + replierId +
            ", taskTitle='" + taskTitle + '\'' +
            ", userName='" + userName + '\'' +
            ", creatorId=" + creatorId +
            ", creatorName='" + creatorName + '\'' +
            ", scopeUserId=" + scopeUserId +
            "} " + super.toString();
    }
}
