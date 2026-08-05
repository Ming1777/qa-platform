package com.example.qaplatform.mapper;

import com.example.qaplatform.entity.Article;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ArticleMapper {

    @Insert("insert into article (user_id, title, summary, content, cover, tags) values (#{userId}, #{title}, #{summary}, #{content}, #{cover}, #{tags})")
    int insert(Article article);

    @Select("""
            select a.*, u.username, u.nickname, u.avatar
            from article a
            left join user u on a.user_id = u.id
            where a.status = 1
            order by a.create_time desc
            """)
    List<Article> findAll();

    @Select("""
            select a.*, u.username, u.nickname, u.avatar
            from article a
            left join user u on a.user_id = u.id
            where a.status = 1
              and (a.title like concat('%', #{keyword}, '%')
                or a.summary like concat('%', #{keyword}, '%')
                or a.content like concat('%', #{keyword}, '%')
                or a.tags like concat('%', #{keyword}, '%'))
            order by a.create_time desc
            """)
    List<Article> search(@Param("keyword") String keyword);

    @Select("""
            select a.*, u.username, u.nickname, u.avatar
            from article a
            left join user u on a.user_id = u.id
            where a.status = 1 and (a.agree_count >= 100 or a.manual_recommend = 1)
            order by a.manual_recommend desc, a.agree_count desc, a.create_time desc
            """)
    List<Article> findRecommended();

    @Select("""
            select a.*, u.username, u.nickname, u.avatar
            from article a
            left join user u on a.user_id = u.id
            where a.id = #{id} and a.status = 1
            """)
    Article findById(Long id);

    @Update("update article set view_count = view_count + 1 where id = #{id}")
    int increaseViewCount(Long id);

    @Update("update article set comment_count = comment_count + 1 where id = #{id}")
    int increaseCommentCount(Long id);

    @Update("update article set comment_count = greatest(comment_count - 1, 0) where id = #{id}")
    int decreaseCommentCount(Long id);

    @Update("update article set agree_count = agree_count + 1 where id = #{id}")
    int increaseLikeCount(Long id);

    @Update("update article set agree_count = greatest(agree_count - 1, 0) where id = #{id}")
    int decreaseLikeCount(Long id);

    @Update("update article set manual_recommend = 1 where id = #{id}")
    int markRecommended(Long id);

    @Update("update article set manual_recommend = 0 where id = #{id}")
    int cancelRecommended(Long id);

    @Update("update article set status = 0 where id = #{id}")
    int deleteById(Long id);
}
