package com.example.optical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("system_log")
public class SystemLog {

    @TableId(value = "log_id", type = IdType.AUTO)
    private Long logId;

    private Long employeeId;
    private String username;
    private String operation;
    private String method;
    private String requestUrl;
    private String ip;
    private String remark;
    private LocalDateTime createTime;
}
