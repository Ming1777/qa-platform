package com.example.qaplatform.mapper;

import com.example.qaplatform.entity.Answer;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AnswerMapper {

    @Insert("insert into answer (question_id, user_id, content) values (#{questionId}, #{userId}, #{content})")
    int insert(Answer answer);

    @Select("""
            select a.*, u.username, u.nickname
            from answer a
            left join user u on a.user_id = u.id
            where a.question_id = #{questionId} and a.status = 1
            order by a.create_time asc
            """)
    List<Answer> findByQuestionId(Long questionId);

    @Select("select * from answer where id = #{id} and status = 1")
    Answer findById(Long id);

    @Update("update answer set status = 0 where id = #{id}")
    int deleteById(Long id);
}
