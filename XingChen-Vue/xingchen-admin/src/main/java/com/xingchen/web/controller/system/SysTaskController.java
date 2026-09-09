package com.xingchen.web.controller.system;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.xingchen.common.core.controller.BaseController;
import com.xingchen.common.core.domain.AjaxResult;
import com.xingchen.common.core.page.TableDataInfo;
import com.xingchen.system.domain.SysTask;
import com.xingchen.system.service.ISysTaskService;

/**
 * 任务派发
 * 
 * @author xingchen
 */
@RestController
@RequestMapping("/system/task")
public class SysTaskController extends BaseController
{
    @Autowired
    private ISysTaskService taskService;

    /**
     * 查询任务列表（管理员看全部，普通用户看分配给自己的）
     */
    @GetMapping("/list")
    public TableDataInfo list(SysTask task)
    {
        startPage();
        List<SysTask> list = taskService.selectTaskList(task);
        return getDataTable(list);
    }

    /**
     * 查询可派发的接收人候选列表
     */
    @PreAuthorize("@ss.hasPermi('hr:task:add')")
    @GetMapping("/userOptions")
    public AjaxResult userOptions()
    {
        return success(taskService.selectUserOptions());
    }

    /**
     * 派发任务
     */
    @PreAuthorize("@ss.hasPermi('hr:task:add')")
    @PostMapping
    public AjaxResult add(@RequestBody SysTask task)
    {
        return toAjax(taskService.insertTask(task));
    }

    /**
     * 接受任务
     */
    @PutMapping("/accept/{id}")
    public AjaxResult accept(@PathVariable Long id)
    {
        return toAjax(taskService.acceptTask(id));
    }

    /**
     * 提交完成结果（进入待验收）
     */
    @PutMapping("/finish/{id}")
    public AjaxResult finish(@PathVariable Long id, @RequestBody Map<String, String> params)
    {
        return toAjax(taskService.finishTask(id, params.get("finishResult")));
    }

    /**
     * 任务发起人验收通过
     */
    @PutMapping("/approve/{id}")
    public AjaxResult approve(@PathVariable Long id)
    {
        return toAjax(taskService.approveTask(id));
    }

    /**
     * 任务发起人驳回（带理由）
     */
    @PutMapping("/reject/{id}")
    public AjaxResult reject(@PathVariable Long id, @RequestBody Map<String, String> params)
    {
        return toAjax(taskService.rejectTask(id, params.get("rejectReason")));
    }

    /**
     * 任务发起人删除自己发布的已完成任务
     */
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(taskService.deleteTask(id));
    }
}
