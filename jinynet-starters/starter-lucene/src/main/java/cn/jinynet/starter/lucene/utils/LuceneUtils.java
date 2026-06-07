package cn.jinynet.starter.lucene.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import java.io.IOException;
import java.nio.file.Paths;

/**
 * Lucene 工具类
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
public class LuceneUtils {

    /**
     * 确保索引目录存在
     *
     */
    private void ensureIndexDirectory(String indexPath, Analyzer analyzer) {
        try {
            Directory dir = FSDirectory.open(Paths.get(indexPath));
            if (!DirectoryReader.indexExists(dir)) {
                IndexWriterConfig config = new IndexWriterConfig(analyzer);
                config.setOpenMode(IndexWriterConfig.OpenMode.CREATE);
                IndexWriter writer = new IndexWriter(dir, config);
                writer.close();
            }
            dir.close();
        } catch (IOException e) {
            log.error("Failed to ensure index directory", e);
        }
    }

    /**
     * 获取索引写入器
     */
    private IndexWriter getIndexWriter(String indexPath, Analyzer analyzer) throws IOException {
        Directory dir = FSDirectory.open(Paths.get(indexPath));
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        config.setOpenMode(IndexWriterConfig.OpenMode.CREATE_OR_APPEND);
        return new IndexWriter(dir, config);
    }

    /**
     * 获取索引搜索器
     */
    private IndexSearcher getIndexSearcher(String indexPath) throws IOException {
        Directory dir = FSDirectory.open(Paths.get(indexPath));
        IndexReader reader = DirectoryReader.open(dir);
        return new IndexSearcher(reader);
    }
}
