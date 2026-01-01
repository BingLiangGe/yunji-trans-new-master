package cn.acheng1314.device.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2022/3/28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeviceMatchVO implements Serializable {

    private String deviceMaster;

    private String deviceSlave;

    private String masterRandom;

    private String slaveRandom;

}
