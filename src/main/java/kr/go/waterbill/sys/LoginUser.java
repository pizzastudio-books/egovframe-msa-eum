package kr.go.waterbill.sys;

import java.io.Serializable;

/**
 * 로그인한 직원. 세션에 통째로 담는다.
 *
 * 톰캣 메모리 세션이라 프로세스가 죽으면 사라지고, 프로세스가 둘이면 한쪽에서 로그인한
 * 사람이 다른 쪽에서는 로그인하지 않은 것이 된다. 10장에서 이 문제를 다룬다.
 */
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;
    private String userNm;
    private String roleCd;
    private String areaCd;
    private String deptCd;

    public boolean isAdmin() {
        return "10".equals(roleCd);
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUserNm() { return userNm; }
    public void setUserNm(String userNm) { this.userNm = userNm; }
    public String getRoleCd() { return roleCd; }
    public void setRoleCd(String roleCd) { this.roleCd = roleCd; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getDeptCd() { return deptCd; }
    public void setDeptCd(String deptCd) { this.deptCd = deptCd; }
}
