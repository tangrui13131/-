-- ----------------------------
-- 1、任务派发表
-- ----------------------------
DROP TABLE IF EXISTS sys_task;
CREATE TABLE sys_task (
  id           BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  task_title   VARCHAR(200)  NOT NULL                COMMENT '任务标题',
  task_content TEXT          NULL                    COMMENT '任务内容',
  assignee_id  BIGINT(20)    NOT NULL                COMMENT '接收人ID',
  creator_id   BIGINT(20)    NOT NULL                COMMENT '派发人ID',
  status       CHAR(1)       DEFAULT '0'             COMMENT '任务状态（0待接受 1进行中 2待验收 3已完成）',
  accept_time  DATETIME      DEFAULT NULL            COMMENT '接受时间',
  finish_result VARCHAR(1000) DEFAULT NULL           COMMENT '完成结果说明',
  finish_time  DATETIME      DEFAULT NULL            COMMENT '验收通过时间',
  reject_reason VARCHAR(500) DEFAULT NULL            COMMENT '驳回理由',
  remark       VARCHAR(255)  DEFAULT NULL            COMMENT '备注',
  create_time  DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '派发时间',
  PRIMARY KEY (id),
  KEY idx_assignee_id (assignee_id),
  KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='任务派发表';

-- ----------------------------
-- 2、任务申诉表
-- ----------------------------
DROP TABLE IF EXISTS sys_task_appeal;
CREATE TABLE sys_task_appeal (
  id          BIGINT(20)    NOT NULL AUTO_INCREMENT COMMENT '申诉ID',
  task_id     BIGINT(20)    NOT NULL                COMMENT '关联任务ID',
  user_id     BIGINT(20)    NOT NULL                COMMENT '申诉人ID',
  appeal_type CHAR(1)       DEFAULT '1'             COMMENT '类型（1申诉 2提问）',
  content     VARCHAR(1000) NOT NULL                COMMENT '申诉/提问内容',
  reply       VARCHAR(1000) DEFAULT NULL            COMMENT '管理员回复',
  status      CHAR(1)       DEFAULT '0'             COMMENT '处理状态（0待回复 1已回复）',
  reply_time  DATETIME      DEFAULT NULL            COMMENT '回复时间',
  replier_id  BIGINT(20)    DEFAULT NULL            COMMENT '回复人ID',
  create_time DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  PRIMARY KEY (id),
  KEY idx_task_id (task_id),
  KEY idx_user_id (user_id),
  KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='任务申诉表';

-- ----------------------------
-- 任务中心菜单（新目录，parent_id=0）
-- 注意：2014~2016 已被积分管理/可视化大屏占用，任务菜单使用 2017~2021
-- 字段顺序：menu_id, menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark
-- ----------------------------

-- 清理已存在的任务中心菜单（保证脚本可重复执行）
delete from sys_role_menu where menu_id in ('2017', '2018', '2019', '2020', '2021');
delete from sys_menu where menu_id in ('2017', '2018', '2019', '2020', '2021');

-- 任务中心目录（M类型）
insert into sys_menu values('2017', '任务中心', '0', '4', 'task', null, '', '', 1, 0, 'M', '0', '0', '', 'list', 'admin', sysdate(), '', null, '任务中心目录');

-- 任务管理菜单（C类型）
insert into sys_menu values('2018', '任务管理', '2017', '1', 'taskManage', 'hr/TaskManage', '', '', 1, 0, 'C', '0', '0', 'hr:task:list', 'documentation', 'admin', sysdate(), '', null, '任务管理菜单');

-- 派发任务按钮（F类型，挂在2018下）
insert into sys_menu values('2019', '派发任务', '2018', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'hr:task:add', '#', 'admin', sysdate(), '', null, '');

-- 申诉管理菜单（C类型）
insert into sys_menu values('2020', '申诉管理', '2017', '2', 'appealManage', 'hr/TaskAppeal', '', '', 1, 0, 'C', '0', '0', 'hr:appeal:list', 'message', 'admin', sysdate(), '', null, '申诉管理菜单');

-- 回复申诉按钮（F类型，挂在2020下）
insert into sys_menu values('2021', '回复申诉', '2020', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'hr:appeal:reply', '#', 'admin', sysdate(), '', null, '');

-- 菜单授权：admin 角色（role_id=1）授予全部
insert into sys_role_menu values ('1', '2017');
insert into sys_role_menu values ('1', '2018');
insert into sys_role_menu values ('1', '2019');
insert into sys_role_menu values ('1', '2020');
insert into sys_role_menu values ('1', '2021');

-- 普通用户角色（role_id=2）：可见任务中心、任务管理、申诉管理（无派发/回复按钮权限）
insert into sys_role_menu values ('2', '2017');
insert into sys_role_menu values ('2', '2018');
insert into sys_role_menu values ('2', '2020');
