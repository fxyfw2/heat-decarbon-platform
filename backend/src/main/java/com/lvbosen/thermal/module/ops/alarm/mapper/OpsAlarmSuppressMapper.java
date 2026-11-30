package com.lvbosen.thermal.module.ops.alarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lvbosen.thermal.module.ops.alarm.entity.OpsAlarmSuppress;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmSuppressVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 告警抑制数据访问。
 */
@Mapper
public interface OpsAlarmSuppressMapper extends BaseMapper<OpsAlarmSuppress> {

    /**
     * 抑制列表查询列：设备名称优先取设备台账，单条告警抑制回退到告警中的设备名称快照。
     */
    String VIEW_SELECT = """
            SELECT s.id AS id,
                   s.device_id AS deviceId,
                   COALESCE(d.device_name, a.device_name) AS deviceName,
                   s.alarm_id AS alarmId,
                   a.alarm_no AS alarmNo,
                   a.alarm_content AS alarmContent,
                   s.suppress_reason AS suppressReason,
                   s.effective_start AS effectiveStart,
                   s.effective_end AS effectiveEnd,
                   s.status AS status,
                   u.real_name AS operatorName,
                   s.create_time AS createTime
            FROM ops_alarm_suppress s
            LEFT JOIN dev_device d ON d.id = s.device_id AND d.deleted = 0
            LEFT JOIN ops_alarm a ON a.id = s.alarm_id AND a.deleted = 0
            LEFT JOIN sys_user u ON u.id = s.operator_id AND u.deleted = 0
            """;

    /**
     * 按设备名称分页查询抑制记录，最新创建的排在前面。
     */
    @Select("<script>" + VIEW_SELECT + """
            WHERE s.deleted = 0
            <if test="deviceName != null and deviceName != ''">
              AND (d.device_name LIKE CONCAT('%', #{deviceName}, '%')
                   OR a.device_name LIKE CONCAT('%', #{deviceName}, '%'))
            </if>
            ORDER BY s.create_time DESC, s.id DESC
            """ + "</script>")
    IPage<AlarmSuppressVO> selectSuppressPage(IPage<AlarmSuppressVO> page,
                                              @Param("deviceName") String deviceName);

    /**
     * 按 ID 读取单条抑制记录，供新增后回显。
     */
    @Select(VIEW_SELECT + " WHERE s.id = #{id} AND s.deleted = 0")
    AlarmSuppressVO selectViewById(@Param("id") Long id);
}
