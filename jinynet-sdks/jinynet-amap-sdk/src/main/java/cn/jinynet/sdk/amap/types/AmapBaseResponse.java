package cn.jinynet.sdk.amap.types;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 高德地图响应基类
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
     * 返回状态说明，当 status 为 0 时，info 会返回具体错误原因，否则返回"OK"。
     *
     * @see <a href="https://lbs.amap.com/api/webservice/guide/tools/info">info 状态表</a>
     */
    private String info;

    /**
     * 响应信息码
     */
    private String infocode;

    /**
     * 判断请求是否成功
     *
     * @return 是否成功
     */
    public boolean isSuccess() {
        return "1".equals(status);
    }

    /**
     * 获取错误信息
     *
     * @return 错误信息，失败时返回 info 内容，成功时返回 null
     */
    public String getErrorMsg() {
        if (!isSuccess()) {
            return info;
        }
        return null;
    }

    /**
     * 获取错误信息（带错误码）
     *
     * @return 格式：errorCode - errorMsg
     */
    public String getErrorDetail() {
        if (!isSuccess()) {
            String code = String.valueOf(infocode);
            String msg = info != null ? info : "未知错误";
            return code + " - " + msg;
        }
        return null;
    }
}
