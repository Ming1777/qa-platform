package com.example.qaplatform.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CommentLikeMapper {

    @Select("select count(*) from comment_like where comment_id = #{commentId} and user_id = #{userId}")
    int countByCommentIdAndUserId(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Insert("insert into comment_like (comment_id, user_id) values (#{commentId}, #{userId})")
    int insert(@Param("commentId") Long commentId, @Param("userId") Long userId);

    @Delete("delete from comment_like where comment_id = #{commentId} and user_id = #{userId}")
    int delete(@Param("commentId") Long commentId, @Param("userId") Long userId);
}
