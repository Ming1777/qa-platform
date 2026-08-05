package com.example.qaplatform.mapper;
import org.apache.ibatis.annotations.Insert;
import com.example.qaplatform.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    @Select("select * from user where id = #{id}")
    User findById(Long id);

    @Select("select * from user where username = #{username}")
    User findByUsername(String username);

    @Insert("insert into user (username, password, nickname, email) values (#{username}, #{password}, #{nickname}, #{email})")
    int insert(User user);

    @Update("update user set avatar = #{avatar} where id = #{id}")
    int updateAvatar(User user);
}
