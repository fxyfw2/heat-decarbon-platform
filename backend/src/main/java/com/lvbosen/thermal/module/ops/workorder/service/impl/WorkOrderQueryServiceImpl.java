package com.lvbosen.thermal.module.ops.workorder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.device.entity.DevDevice;
import com.lvbosen.thermal.module.device.mapper.DevDeviceMapper;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderQuery;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrder;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderSource;
import com.lvbosen.thermal.module.ops.workorder.mapper.OpsWorkOrderMapper;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderQueryService;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderStatsRow;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderViewConverter;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderStatsVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * 维保工单查询实现。
 *
 * <p>看板返回来源筛选后的全部工单，列头计数与卡片由前端基于同一份数据计算，天然一致。
 * 统计月取当前自然月；当前月没有工单时回退到最新工单所在月，避免演示种子截止后
 * 四项统计长期为 0（与运行总览的统计锚点口径一致）。</p>
 */
@Service
@RequiredArgsConstructor
public class WorkOrderQueryServiceImpl implements WorkOrderQueryService {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private static final int COST_SCALE = 1;

    private final OpsWorkOrderMapper workOrderMapper;

    private final DevDeviceMapper deviceMapper;

    @Override
    public List<WorkOrderVO> listBoard(WorkOrderQuery query) {
        WorkOrderSource source = parseSource(query.getSource());
        LambdaQueryWrapper<OpsWorkOrder> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(source != null, OpsWorkOrder::getOrderSource, source == null ? null : source.name())
                .orderByDesc(OpsWorkOrder::getCreateTime)
                .orderByDesc(OpsWorkOrder::getId);
        return workOrderMapper.selectList(wrapper).stream()
                .map(WorkOrderViewConverter::toVO)
                .toList();
    }

    @Override
    public WorkOrderStatsVO stats() {
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate month = currentMonth;
        WorkOrderStatsRow row = selectStats(currentMonth);
        if (row.getMonthTotal() == 0) {
            LocalDateTime latest = workOrderMapper.selectLatestCreateTime();
            if (latest != null) {
                LocalDate latestMonth = latest.toLocalDate().withDayOfMonth(1);
                if (!latestMonth.equals(currentMonth)) {
                    month = latestMonth;
                    row = selectStats(month);
                }
            }
        }

        WorkOrderStatsVO vo = new WorkOrderStatsVO();
        vo.setStatMonth(month.format(MONTH_FORMAT));
        vo.setMonthTotal(row.getMonthTotal());
        vo.setClosedRate(row.getMonthTotal() == 0
                ? 0
                : (int) (row.getClosedCount() * 100 / row.getMonthTotal()));
        vo.setAvgCostHours(scaleCost(row.getAvgCostHours()));
        vo.setOverdueCount(row.getOverdueCount());
        return vo;
    }

    @Override
    public List<DeviceOptionVO> listDevices() {
        List<DevDevice> devices = deviceMapper.selectList(Wrappers.<DevDevice>lambdaQuery()
                .select(DevDevice::getId, DevDevice::getDeviceName)
                .orderByAsc(DevDevice::getId));
        return devices.stream().map(device -> {
            DeviceOptionVO option = new DeviceOptionVO();
            option.setId(device.getId());
            option.setName(device.getDeviceName());
            return option;
        }).toList();
    }

    private WorkOrderStatsRow selectStats(LocalDate month) {
        LocalDateTime monthStart = month.atStartOfDay();
        LocalDateTime monthEnd = month.plusMonths(1).atStartOfDay();
        WorkOrderStatsRow row = workOrderMapper.selectStats(monthStart, monthEnd);
        return row == null ? new WorkOrderStatsRow() : row;
    }

    private static BigDecimal scaleCost(BigDecimal average) {
        return average == null ? null : average.setScale(COST_SCALE, RoundingMode.HALF_UP);
    }

    private static WorkOrderSource parseSource(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return WorkOrderSource.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "工单来源不合法");
        }
    }
}
