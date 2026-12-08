package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户 Mapper（纯注解式 MyBatis）。
 * 登录密码改为 BCrypt 校验，故登录流程为 findByUserId + BCrypt.checkpw，
 * 不再使用 SQL 精确匹配密码。
 */
@Mapper
public interface UserMapper {

    @Select("SELECT * FROM tb_user WHERE user_id = #{userId} AND status = 1")
    User findByUserId(@Param("userId") String userId);

    @Select("SELECT * FROM tb_user WHERE id = #{id}")
    User findById(@Param("id") Long id);

    @Select("SELECT * FROM tb_user WHERE status = 1 ORDER BY gmt_create DESC")
    List<User> findAll();

    @Insert("INSERT INTO tb_user (status, user_id, user_name, password, email, phone, admin, creator, modifier) " +
            "VALUES (#{status}, #{userId}, #{userName}, #{password}, #{email}, #{phone}, #{admin}, #{creator}, #{modifier})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE tb_user SET password = #{password}, modifier = #{modifier} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password, @Param("modifier") String modifier);

    @Update("UPDATE tb_user SET status = 2, modifier = #{modifier} WHERE user_id = #{userId}")
    int disableUser(@Param("userId") String userId, @Param("modifier") String modifier);

    @Select("SELECT COUNT(*) FROM tb_user WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") String userId);
}
