package com.xingchen.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.xingchen.common.annotation.Excel;
import com.xingchen.common.core.domain.BaseEntity;

/**
 * 任务派发对象 sys_task
 * 
 * @author xingchen
 */
public class SysTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long id;

    /** 任务标题 */
    @Excel(name = "任务标题")
    private String taskTitle;

    /** 任务内容 */
    @Excel(name = "任务内容")
    private String taskContent;

    /** 接收人ID */
    @Excel(name = "接收人ID")
    private Long assigneeId;

    /** 派发人ID */
    @Excel(name = "派发人ID")
    private Long creatorId;

    /** 任务状态（0待接受 1进行中 2待验收 3已完成） */
    @Excel(name = "任务状态", readConverterExp = "0=待接受,1=进行中,2=待验收,3=已完成")
    private String status;

    /** 接受时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "接受时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date acceptTime;

    /** 完成结果说明 */
    @Excel(name = "完成结果")
    private String finishResult;

    /** 验收通过时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date finishTime;

    /** 驳回理由 */
    @Excel(name = "驳回理由")
    private String rejectReason;

    /** 接收人昵称（关联查询） */
    @Excel(name = "接收人")
    private String assigneeName;

    /** 派发人昵称（关联查询） */
    @Excel(name = "派发人")
    private String creatorName;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setTaskTitle(String taskTitle)
    {
        this.taskTitle = taskTitle;
    }

    public String getTaskTitle()
    {
        return taskTitle;
    }
    public void setTaskContent(String taskContent)
    {
        this.taskContent = taskContent;
    }

    public String getTaskContent()
    {
        return taskContent;
    }
    public void setAssigneeId(Long assigneeId)
    {
        this.assigneeId = assigneeId;
    }

    public Long getAssigneeId()
    {
        return assigneeId;
    }
    public void setCreatorId(Long creatorId)
    {
        this.creatorId = creatorId;
    }

    public Long getCreatorId()
    {
        return creatorId;
    }
    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }
    public void setAcceptTime(Date acceptTime)
    {
        this.acceptTime = acceptTime;
    }

    public Date getAcceptTime()
    {
        return acceptTime;
    }
    public void setFinishResult(String finishResult)
    {
        this.finishResult = finishResult;
    }

    public String getFinishResult()
    {
        return finishResult;
    }
    public void setFinishTime(Date finishTime)
    {
        this.finishTime = finishTime;
    }

    public Date getFinishTime()
    {
        return finishTime;
    }
    public void setRejectReason(String rejectReason)
    {
        this.rejectReason = rejectReason;
    }

    public String getRejectReason()
    {
        return rejectReason;
    }
    public void setAssigneeName(String assigneeName)
    {
        this.assigneeName = assigneeName;
    }

    public String getAssigneeName()
    {
        return assigneeName;
    }
    public void setCreatorName(String creatorName)
    {
        this.creatorName = creatorName;
    }

    public String getCreatorName()
    {
        return creatorName;
    }

    @Override
    public String toString() {
        return "SysTask{" +
            "id=" + id +
            ", taskTitle='" + taskTitle + '\'' +
            ", taskContent='" + taskContent + '\'' +
            ", assigneeId=" + assigneeId +
            ", creatorId=" + creatorId +
            ", status='" + status + '\'' +
            ", acceptTime=" + acceptTime +
            ", finishResult='" + finishResult + '\'' +
            ", finishTime=" + finishTime +
            ", rejectReason='" + rejectReason + '\'' +
            ", assigneeName='" + assigneeName + '\'' +
            ", creatorName='" + creatorName + '\'' +
            "} " + super.toString();
    }
}
