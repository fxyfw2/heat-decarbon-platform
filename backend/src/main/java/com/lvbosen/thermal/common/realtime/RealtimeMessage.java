package com.lvbosen.thermal.common.realtime;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 实时通道消息信封，前端按 {@code type} 分发到对应处理逻辑。
 *
 * @param <T> 消息负载类型
 */
@Getter
public class RealtimeMessage<T> {

    /**
     * 运行模式状态推送。
     */
    public static final String TYPE_MODE_STATE = "MODE_STATE";

    /**
     * 3D 组态遥测推送：设备运行状态与测点最新值。
     */
    public static final String TYPE_DEVICE_TELEMETRY = "DEVICE_TELEMETRY";

    private final String type;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private final LocalDateTime timestamp;

    private final T data;

    private RealtimeMessage(String type, T data) {
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.data = data;
    }

    public static <T> RealtimeMessage<T> of(String type, T data) {
        return new RealtimeMessage<>(type, data);
    }
}
