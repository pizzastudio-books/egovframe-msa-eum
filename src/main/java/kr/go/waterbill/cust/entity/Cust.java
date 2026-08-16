package kr.go.waterbill.cust.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * 수용가 JPA 엔티티.
 *
 * 2019년에 연락처 수정 화면을 JPA 로 새로 만들다 중단했다. 그때 만든 것이 이 클래스와
 * CustService.updateContact 하나뿐이다. 조회는 지금도 전부 MyBatis 로 돈다.
 *
 * root-context.xml 의 이름 규칙이 PhysicalNamingStrategyStandardImpl 이라 필드 이름을
 * 컬럼 이름으로 바꿔 주지 않는다. 그래서 컬럼 이름을 하나씩 적어 두었다.
 */
@Entity
@Table(name = "tb_cust")
public class Cust implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "cust_no", length = 12)
    private String custNo;

    @Column(name = "cust_nm", length = 60, nullable = false)
    private String custNm;

    @Column(name = "area_cd", length = 6, nullable = false)
    private String areaCd;

    @Column(name = "addr", length = 200, nullable = false)
    private String addr;

    @Column(name = "addr_detail", length = 100)
    private String addrDetail;

    @Column(name = "tel_no", length = 20)
    private String telNo;

    @Column(name = "mobile_no", length = 20)
    private String mobileNo;

    @Column(name = "use_type_cd", length = 4, nullable = false)
    private String useTypeCd;

    @Column(name = "family_cnt", nullable = false)
    private short familyCnt;

    @Column(name = "bank_cd", length = 3)
    private String bankCd;

    /** 자동이체 계좌. 암호화하지 않았다. 2019년에 옮길 때도 그대로 두었다 */
    @Column(name = "account_no", length = 30)
    private String accountNo;

    @Temporal(TemporalType.DATE)
    @Column(name = "open_dt", nullable = false)
    private Date openDt;

    @Temporal(TemporalType.DATE)
    @Column(name = "close_dt")
    private Date closeDt;

    @Column(name = "use_yn", length = 1, nullable = false)
    private String useYn;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "reg_dt", nullable = false, updatable = false)
    private Date regDt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "upd_dt")
    private Date updDt;

    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getCustNm() { return custNm; }
    public void setCustNm(String custNm) { this.custNm = custNm; }
    public String getAreaCd() { return areaCd; }
    public void setAreaCd(String areaCd) { this.areaCd = areaCd; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getAddrDetail() { return addrDetail; }
    public void setAddrDetail(String addrDetail) { this.addrDetail = addrDetail; }
    public String getTelNo() { return telNo; }
    public void setTelNo(String telNo) { this.telNo = telNo; }
    public String getMobileNo() { return mobileNo; }
    public void setMobileNo(String mobileNo) { this.mobileNo = mobileNo; }
    public String getUseTypeCd() { return useTypeCd; }
    public void setUseTypeCd(String useTypeCd) { this.useTypeCd = useTypeCd; }
    public short getFamilyCnt() { return familyCnt; }
    public void setFamilyCnt(short familyCnt) { this.familyCnt = familyCnt; }
    public String getBankCd() { return bankCd; }
    public void setBankCd(String bankCd) { this.bankCd = bankCd; }
    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }
    public Date getOpenDt() { return openDt; }
    public void setOpenDt(Date openDt) { this.openDt = openDt; }
    public Date getCloseDt() { return closeDt; }
    public void setCloseDt(Date closeDt) { this.closeDt = closeDt; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
    public Date getUpdDt() { return updDt; }
    public void setUpdDt(Date updDt) { this.updDt = updDt; }
}
