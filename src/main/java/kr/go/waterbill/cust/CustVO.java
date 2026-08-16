package kr.go.waterbill.cust;

import java.io.Serializable;

import java.math.BigDecimal;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 수용가.
 *
 * 성명·주소·연락처·계좌가 한 클래스에 다 들어 있다. 목록 화면에서도 이 값이 그대로 나간다.
 * 13장 점검 대응에서 이 자리를 다시 본다.
 *
 * 뒤쪽 필드는 조인해서 가져오는 이름과 화면 표시용 문자열이다. tb_cust 에는 없다.
 */
public class CustVO implements Serializable {

    // 10.3절. 최근 본 수용가를 세션에 담는데 세션이 파드 밖으로 나갔다.
    private static final long serialVersionUID = 1L;

    private String custNo;
    private String custNm;
    private String areaCd;
    private String addr;
    private String addrDetail;
    private String telNo;
    private String mobileNo;
    private String useTypeCd;
    private int familyCnt;
    private String bankCd;
    private String accountNo;
    /** 화면에서 yyyy-MM-dd 로 넘어온다 */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date openDt;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date closeDt;
    private String useYn;
    private Date regDt;
    private Date updDt;

    /** tb_area 에서 조인 */
    private String areaNm;
    /** tb_use_type 에서 조인 */
    private String useTypeNm;
    /** tb_meter 에서 조인. 계량기가 둘 이상이면 번호가 작은 것 하나만 온다 */
    private String meterNo;
    private BigDecimal lastIdx;

    /** 화면에 그대로 뿌리는 문자열. JSTL core 만 쓰기 때문에 SQL 에서 만들어 온다 */
    private String openDtStr;
    private String closeDtStr;
    private String fullAddr;
    private String bankNm;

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
    public int getFamilyCnt() { return familyCnt; }
    public void setFamilyCnt(int familyCnt) { this.familyCnt = familyCnt; }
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
    public String getAreaNm() { return areaNm; }
    public void setAreaNm(String areaNm) { this.areaNm = areaNm; }
    public String getUseTypeNm() { return useTypeNm; }
    public void setUseTypeNm(String useTypeNm) { this.useTypeNm = useTypeNm; }
    public String getMeterNo() { return meterNo; }
    public void setMeterNo(String meterNo) { this.meterNo = meterNo; }
    public BigDecimal getLastIdx() { return lastIdx; }
    public void setLastIdx(BigDecimal lastIdx) { this.lastIdx = lastIdx; }
    public String getOpenDtStr() { return openDtStr; }
    public void setOpenDtStr(String openDtStr) { this.openDtStr = openDtStr; }
    public String getCloseDtStr() { return closeDtStr; }
    public void setCloseDtStr(String closeDtStr) { this.closeDtStr = closeDtStr; }
    public String getFullAddr() { return fullAddr; }
    public void setFullAddr(String fullAddr) { this.fullAddr = fullAddr; }
    public String getBankNm() { return bankNm; }
    public void setBankNm(String bankNm) { this.bankNm = bankNm; }
}
