package com.lvbosen.thermal.module.ops.workorder.service;

import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderQuery;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderDetailVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderStatsVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;

import java.util.List;
import java.util.Map;

/**
 * 维保工单查询服务：看板、详情、四项统计与设备下拉。
 */
public interface WorkOrderQueryService {

    /**
     * 按来源返回全部工单，前端按状态分列组成看板。
     */
    List<WorkOrderVO> listBoard(WorkOrderQuery query);

    /**
     * 读取单张工单详情，含流转时间线与附件列表。
     */
    WorkOrderDetailVO getDetail(Long id);

    /**
     * 统计月工单数、闭环率、平均处理时长与未闭环超时数。
     */
    WorkOrderStatsVO stats();

    /**
     * 建单可选的设备下拉。
     */
    List<DeviceOptionVO> listDevices();

    /**
     * 全部未闭环的健康预警工单，按设备 ID 索引；同一设备保留最新一条。
     */
    Map<Long, String> openHealthOrderNos();

    /**
     * 指定设备当前未闭环的健康预警工单号；无则返回 {@code null}。
     */
    String findOpenHealthOrderNo(Long deviceId);
}
