package cn.jinynet.starter.lucene.types.properties;

import lombok.Data;
import org.apache.lucene.analysis.Analyzer;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

import static cn.jinynet.starter.common.types.StarterConst.CONF_PREFIX;

/**
 * Lucene 配置属性
 *
 * @author jinty
 * @since 1.0
 */
@Data
@ConfigurationProperties(prefix = CONF_PREFIX + ".lucene")
public class LuceneProperties {

    /**
     * 是否启用
     */
    private boolean enabled = false;

    /**
     * 全文索引配置
     */
    private Map<String, FullTextIndex> indexMap;

    /**
     * 索引配置
     */
    @Data
    public static class FullTextIndex {
        /**
         * 索引名称
         */
        private String name;
        /**
         * 索引目录
         */
        private String path;
        /**
         * 分词器
         */
        private Class<? extends Analyzer> analyzer;
    }
}
