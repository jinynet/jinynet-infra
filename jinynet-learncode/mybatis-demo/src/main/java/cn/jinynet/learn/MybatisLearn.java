package cn.jinynet.learn;

import cn.jinynet.learn.entity.Blog;
import cn.jinynet.learn.mapper.BlogMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.IOException;
import java.io.InputStream;

/**
 * <a href="https://mybatis.org/mybatis-3/zh_CN/getting-started.html">Mybatis 入门</a>
 *
 * @author jinty
 * @since 1.0
 */
@Slf4j
public class MybatisLearn {

    public static void main(String[] args) throws IOException {

        //从 XML 中构建 SqlSessionFactory
        String resource = "mybatis-config.xml";
        InputStream inputStream = Resources.getResourceAsStream(resource);

        // 1.构建工厂（初始化流程断点入口）
        SqlSessionFactory sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);

        // 2.获取会话
        try (SqlSession sqlSession = sqlSessionFactory.openSession()) {
            // 3.获取Mapper代理（动态代理断点入口）
            BlogMapper mapper = sqlSession.getMapper(BlogMapper.class);

            // 4.执行查询（完整执行主流程断点）
            Blog blog = mapper.selectBlog(1L);

            log.info("blog: {}", blog);
        }

    }
}
