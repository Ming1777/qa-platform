package com.example.qaplatform.mapper;

import com.example.qaplatform.entity.Comment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CommentMapper {

    @Insert("insert into comment_info (user_id, target_type, target_id, content, image) values (#{userId}, #{targetType}, #{targetId}, #{content}, #{image})")
    int insert(Comment comment);

    @Select("""
            select ranked.*
            from (
                select c.*, u.username, u.nickname, u.avatar,
                       row_number() over (
                           order by coalesce(c.like_count, 0) desc, c.create_time desc, c.id desc
                       ) as like_order
                from comment_info c
                left join user u on c.user_id = u.id
                where c.target_type = #{targetType} and c.target_id = #{targetId} and c.status = 1
            ) ranked
            order by
                case when ranked.like_order <= 5 then 0 else 1 end,
                case when ranked.like_order <= 5 then ranked.like_order end,
                case when ranked.like_order > 5 then ranked.create_time end desc,
                ranked.id desc
            """)
    List<Comment> findByTarget(@Param("targetType") String targetType, @Param("targetId") Long targetId);

    @Select("select * from comment_info where id = #{id} and status = 1")
    Comment findById(Long id);

    @Update("update comment_info set like_count = like_count + 1 where id = #{id}")
    int increaseLikeCount(Long id);

    @Update("update comment_info set like_count = greatest(like_count - 1, 0) where id = #{id}")
    int decreaseLikeCount(Long id);

    @Update("update comment_info set status = 0 where id = #{id}")
    int deleteById(Long id);
}
