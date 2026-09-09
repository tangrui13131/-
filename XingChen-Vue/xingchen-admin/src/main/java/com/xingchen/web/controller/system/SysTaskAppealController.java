package com.xingchen.web.controller.system;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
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
import com.xingchen.system.domain.SysTaskAppeal;
import com.xingchen.system.service.ISysTaskAppealService;

/**
 * 任务申诉
 * 
 * @author xingchen
 */
@RestController
@RequestMapping("/system/appeal")
public class SysTaskAppealController extends BaseController
{
    @Autowired
    private ISysTaskAppealService taskAppealService;

    /**
     * 查询申诉列表（管理员看全部，普通用户看自己提交的）
     */
    @GetMapping("/list")
    public TableDataInfo list(SysTaskAppeal taskAppeal)
    {
        startPage();
        List<SysTaskAppeal> list = taskAppealService.selectTaskAppealList(taskAppeal);
        return getDataTable(list);
    }

    /**
     * 提交申诉/提问
     */
    @PostMapping
    public AjaxResult add(@RequestBody SysTaskAppeal taskAppeal)
    {
        return toAjax(taskAppealService.insertTaskAppeal(taskAppeal));
    }

    /**
     * 回复申诉
     */
    @PreAuthorize("@ss.hasPermi('hr:appeal:reply')")
    @PutMapping("/reply/{id}")
    public AjaxResult reply(@PathVariable Long id, @RequestBody Map<String, String> params)
    {
        String reply = params.get("reply");
        return toAjax(taskAppealService.replyTaskAppeal(id, reply));
    }
}
