package com.example.qaplatform.mapper;

import com.example.qaplatform.entity.Question;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface QuestionMapper {

    @Insert("insert into question (user_id, title, content, tags) values (#{userId}, #{title}, #{content}, #{tags})")
    int insert(Question question);

    @Select("select * from question where status = 1 order by create_time desc")
    List<Question> findAll();

    @Select("select * from question where id = #{id} and status = 1")
    Question findById(Long id);

    @Update("update question set view_count = view_count + 1 where id = #{id}")
    int increaseViewCount(Long id);

    @Update("update question set answer_count = answer_count + 1 where id = #{id}")
    int increaseAnswerCount(Long id);

    @Update("update question set answer_count = greatest(answer_count - 1, 0) where id = #{id}")
    int decreaseAnswerCount(Long id);

    @Update("update question set status = 0 where id = #{id} and user_id = #{userId}")
    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);
}
