package edu.campus.schoolswap.auth;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    UserAccount findByUsername(@Param("username") String username);
    UserAccount findByUserId(@Param("userId") String userId);
    int insert(@Param("userId") String userId, @Param("username") String username,
               @Param("passwordHash") String passwordHash, @Param("displayName") String displayName,
               @Param("phone") String phone);
    int insertAdmin(@Param("userId") String userId, @Param("username") String username,
                    @Param("passwordHash") String passwordHash);
    int insertWithRole(@Param("userId") String userId, @Param("username") String username,
                       @Param("passwordHash") String passwordHash, @Param("displayName") String displayName,
                       @Param("phone") String phone, @Param("role") int role);
    int updateProfile(@Param("userId") String userId, @Param("displayName") String displayName,
                      @Param("phone") String phone);
    UserAccount findByUserIdIncludingDisabled(@Param("userId") String userId);
    int setAccountStatus(@Param("userId") String userId, @Param("status") int status);
    java.util.List<AdminUserView> findUsers();
}
