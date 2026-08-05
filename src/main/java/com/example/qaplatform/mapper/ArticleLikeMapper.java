package com.example.qaplatform.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

@Mapper
public interface ArticleLikeMapper {

    @Select("select count(*) from article_like where article_id = #{articleId} and user_id = #{userId}")
    int countByArticleIdAndUserId(@Param("articleId") Long articleId, @Param("userId") Long userId);

    @Insert("insert into article_like (article_id, user_id) values (#{articleId}, #{userId})")
    int insert(@Param("articleId") Long articleId, @Param("userId") Long userId);

    @Delete("delete from article_like where article_id = #{articleId} and user_id = #{userId}")
    int delete(@Param("articleId") Long articleId, @Param("userId") Long userId);
}
