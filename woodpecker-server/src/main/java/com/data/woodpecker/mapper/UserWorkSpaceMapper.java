package com.data.woodpecker.mapper;

import com.data.woodpecker.entity.UserWorkSpace;
import com.data.woodpecker.vo.UserVO;
import com.data.woodpecker.vo.WorkSpaceVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户-工作空间关联 Mapper（纯注解式 MyBatis）。
 * 承载两条 JOIN 查询：
 * listWorkSpaceByUserId（用户所属空间）、listUserByWorkspaceId（空间成员分页）。
 */
@Mapper
public interface UserWorkSpaceMapper {

    @Insert("INSERT INTO tb_user_workspace (user_id, workspace_id, role_id, create_by, create_time, update_by, update_time) " +
            "VALUES (#{userId}, #{workspaceId}, #{roleId}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserWorkSpace userWorkSpace);

    /** 查询用户所属的所有工作空间 */
    @Select("SELECT w.* FROM tb_workspace w JOIN tb_user_workspace uw ON w.id = uw.workspace_id " +
            "WHERE uw.user_id = #{userId} ORDER BY w.create_time DESC")
    List<WorkSpaceVO> listWorkSpaceByUserId(@Param("userId") Long userId);

    /** 分页查询工作空间成员 */
    @Select("SELECT u.id, u.user_id, u.user_name, u.email, u.phone FROM tb_user u " +
            "JOIN tb_user_workspace uw ON u.id = uw.user_id WHERE uw.workspace_id = #{workspaceId} " +
            "ORDER BY uw.update_time DESC LIMIT #{offset}, #{pageSize}")
    List<UserVO> listUserByWorkspaceId(@Param("workspaceId") Long workspaceId,
                                       @Param("offset") int offset,
                                       @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM tb_user_workspace WHERE workspace_id = #{workspaceId}")
    long countUserByWorkspaceId(@Param("workspaceId") Long workspaceId);

    @Select("SELECT * FROM tb_user_workspace WHERE user_id = #{userId} AND workspace_id = #{workspaceId} LIMIT 1")
    UserWorkSpace selectByUserIdAndWorkspaceId(@Param("userId") Long userId, @Param("workspaceId") Long workspaceId);

    @Select("SELECT * FROM tb_user_workspace WHERE user_id = #{userId}")
    List<UserWorkSpace> listByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM tb_user_workspace WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM tb_user_workspace WHERE user_id = #{userId} AND workspace_id = #{workspaceId}")
    int deleteByUserIdAndWorkspaceId(@Param("userId") Long userId, @Param("workspaceId") Long workspaceId);
}
