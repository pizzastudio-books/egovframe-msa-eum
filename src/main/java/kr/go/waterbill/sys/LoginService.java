package kr.go.waterbill.sys;

import javax.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginService {

    @Resource
    private UserMapper userMapper;

    /**
     * 비밀번호를 SHA-256 한 번만 돌려 저장했다. 소금을 안 썼다.
     * 감리에서 매번 지적받는 자리다. 13장 점검 대응에서 다룬다.
     */
    @Transactional
    public LoginUser login(String userId, String rawPasswd) {
        String hashed = PasswordUtil.sha256(rawPasswd);
        UserVO user = userMapper.selectByIdAndPasswd(userId, hashed);
        if (user == null) {
            return null;
        }
        userMapper.updateLastLogin(userId);

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUserNm(user.getUserNm());
        loginUser.setRoleCd(user.getRoleCd());
        loginUser.setAreaCd(user.getAreaCd());
        loginUser.setDeptCd(user.getDeptCd());
        return loginUser;
    }
}
