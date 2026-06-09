package cn.jinynet.sdk.amap.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 高德地图响应
 * <p>
 * Note: 部分返回值当返回值存在时，将以字符串类型返回；当返回值不存在时，则以数组类型返回。
 *
 * @author jinty
 * @since 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AmapBaseResponse {
    /**
     * 返回结果状态值
     * 返回值为 0 或 1，0 表示请求失败；1 表示请求成功。
     */
    private String status;
    /**
     * 响应结果数目
     */
    private String count;
    /**
     * 返回状态说明，当 status 为 0 时，info 会返回具体错误原因，否则返回“OK”。详情可以参阅 <a href="https://lbs.amap.com/api/webservice/guide/tools/info">info 状态表</a>
     */
    private String info;
    /**
     * 响应信息码
     */
    private String infocode;



    public boolean isSuccess() {
        return "1".equals(status);
    }
}
