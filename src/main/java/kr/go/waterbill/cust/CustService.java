package kr.go.waterbill.cust;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kr.go.waterbill.common.CodeService;
import kr.go.waterbill.cust.entity.Cust;

/**
 * 수용가 조회·등록·수정.
 *
 * 조회는 전부 MyBatis 다. 2019년에 JPA 로 옮기려던 흔적이 updateContact 하나 남아 있다.
 */
@Service
public class CustService {

    private static final Logger log = LoggerFactory.getLogger(CustService.class);

    /** 첨부와 내려받기 파일을 두는 자리. 서버 로컬 디스크 경로를 코드에 적어 두었다 */
    private static final String ATTACH_DIR = "/data/attach";

    @Resource
    private CustMapper custMapper;

    @Resource
    private CodeService codeService;

    @Resource
    private CustLinkService custLinkService;

    /**
     * 2019년에 넣은 JPA 접근이다. 트랜잭션 관리자가 DataSourceTransactionManager 하나뿐이라
     * 이 EntityManager 는 @Transactional 이 잡은 트랜잭션과 같은 트랜잭션에 들어가지 않는다.
     * updateContact 에 그 결과를 적어 두었다.
     */
    @PersistenceContext
    private EntityManager em;

    /**
     * 급수구역 목록을 프로세스 안 맵에 담아 둔다.
     * 서버가 한 대일 때 만든 방식이다. 급수구역을 고치면 서버를 다시 실행해야 반영된다.
     * 10장에서 파드가 2개가 되면 두 파드가 서로 다른 목록을 보여 준다.
     */
    private final Map<String, List<Map<String, Object>>> baseCache =
            new HashMap<String, List<Map<String, Object>>>();

    public List<CustVO> getCustList(CustSearchVO search) {
        int total = custMapper.selectListCount(search);
        search.setTotalCount(total);
        if (total == 0) {
            return new ArrayList<CustVO>();
        }
        List<CustVO> list = custMapper.selectList(search);
        for (int i = 0; i < list.size(); i++) {
            CustVO cust = list.get(i);
            cust.setUseTypeNm(codeService.getCodeName("USETYPE", cust.getUseTypeCd()));
            cust.setBankNm(codeService.getCodeName("BANK", cust.getBankCd()));
        }
        return list;
    }

    public CustVO getCust(String custNo) {
        CustVO cust = custMapper.selectCust(custNo);
        if (cust == null) {
            return null;
        }
        cust.setUseTypeNm(codeService.getCodeName("USETYPE", cust.getUseTypeCd()));
        cust.setBankNm(codeService.getCodeName("BANK", cust.getBankCd()));
        return cust;
    }

    public List<Map<String, Object>> getRecentReading(String custNo) {
        return custMapper.selectRecentReading(custNo);
    }

    public List<Map<String, Object>> getAreaList() {
        List<Map<String, Object>> list = baseCache.get("AREA");
        if (list == null) {
            list = custMapper.selectAreaList();
            baseCache.put("AREA", list);
        }
        return list;
    }

    public List<Map<String, Object>> getUseTypeList() {
        List<Map<String, Object>> list = baseCache.get("USETYPE");
        if (list == null) {
            list = custMapper.selectUseTypeList();
            baseCache.put("USETYPE", list);
        }
        return list;
    }

    /**
     * 수용가 등록.
     *
     * 세대원 수를 행정정보 공동이용으로 확인한다. 상대가 안 받으면 그 값만 0 으로 두고
     * 등록은 그대로 진행한다. 7장과 17장에서 이 호출을 다시 본다.
     */
    @Transactional
    public String insertCust(CustVO cust) {
        String custNo = custMapper.selectNextCustNo(cust.getAreaCd());
        cust.setCustNo(custNo);
        if (cust.getUseYn() == null || cust.getUseYn().length() == 0) {
            cust.setUseYn("Y");
        }
        if (cust.getOpenDt() == null) {
            cust.setOpenDt(new Date());
        }

        int familyCnt = custLinkService.getFamilyCnt(cust.getCustNm(), cust.getAddr());
        if (familyCnt > 0) {
            cust.setFamilyCnt(familyCnt);
        }

        custMapper.insertCust(cust);
        log.info("수용가 등록 custNo={} custNm={}", custNo, cust.getCustNm());
        return custNo;
    }

    @Transactional
    public void updateCust(CustVO cust) {
        custMapper.updateCust(cust);
        log.info("수용가 수정 custNo={}", cust.getCustNo());
    }

    @Transactional
    public void closeCust(CustVO cust) {
        cust.setUseYn("N");
        custMapper.updateClose(cust);
    }

    /**
     * 연락처만 고치는 화면이다. 2019년에 이 화면 하나만 JPA 로 만들다 중단했다.
     *
     * 여기서 고친 값이 화면에는 바뀐 것처럼 보이는데 다음 날 조회하면 예전 값이 나온다는
     * 민원이 해마다 두어 건 들어온다. 원인은 트랜잭션 관리자다. root-context.xml 에는
     * DataSourceTransactionManager 하나만 있고 JpaTransactionManager 가 없다. 그래서
     * @Transactional 이 잡은 것은 JDBC 커넥션의 트랜잭션이고, 이 EntityManager 가 만든
     * 영속성 컨텍스트는 그 트랜잭션 밖에 있다. 메서드가 끝날 때 JDBC 쪽만 커밋되고
     * JPA 쪽 변경은 커밋되지 않는다. 13장에서 경계를 그을 때 이 자리를 먼저 손본다.
     */
    @Transactional
    public void updateContact(String custNo, String telNo, String mobileNo) {
        Cust entity = em.find(Cust.class, custNo);
        if (entity == null) {
            log.warn("연락처 수정 대상 없음 custNo={}", custNo);
            return;
        }
        entity.setTelNo(telNo);
        entity.setMobileNo(mobileNo);
        entity.setUpdDt(new Date());
        em.merge(entity);
        em.flush();
        log.info("연락처 수정 custNo={}", custNo);
    }

    /**
     * 수용가 목록 내려받기.
     *
     * 서버 로컬 디스크에 CSV 를 만들고 그 경로를 돌려준다. 성명·주소·연락처·계좌가
     * 그대로 들어간다. 만든 파일을 지우는 자리는 없다.
     * 3장에서 컨테이너에 넣을 때, 10장에서 파드를 늘릴 때 이 경로가 문제가 된다.
     */
    public String makeCustCsv(CustSearchVO search, String userId) {
        search.setPage(1);
        search.setSize(100000);
        List<CustVO> list = custMapper.selectList(search);

        String fileName = "cust_" + userId + "_" + System.currentTimeMillis() + ".csv";
        String filePath = ATTACH_DIR + "/temp/" + fileName;

        OutputStreamWriter writer = null;
        try {
            File dir = new File(ATTACH_DIR + "/temp");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            writer = new OutputStreamWriter(new FileOutputStream(filePath), "MS949");
            writer.write("수용가번호,성명,급수구역,주소,연락처,휴대폰,은행,계좌번호\n");
            for (int i = 0; i < list.size(); i++) {
                CustVO cust = list.get(i);
                writer.write(cust.getCustNo() + "," + cust.getCustNm() + ","
                        + nvl(cust.getAreaNm()) + "," + nvl(cust.getFullAddr()) + ","
                        + nvl(cust.getTelNo()) + "," + nvl(cust.getMobileNo()) + ","
                        + nvl(cust.getBankCd()) + "," + nvl(cust.getAccountNo()) + "\n");
            }
            writer.flush();
            log.info("수용가 목록 내려받기 {} 건 {}", list.size(), filePath);
            return filePath;
        } catch (Exception e) {
            // 예외를 삼키고 로그만 남긴다. 화면에는 아무 말도 나가지 않는다. 20장에서 다룬다.
            log.error("수용가 목록 파일 만들기 실패 " + filePath, e);
            return null;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Exception ignore) {
                    // 닫다가 나는 오류는 그냥 넘어간다
                }
            }
        }
    }

    private String nvl(String value) {
        return value == null ? "" : value;
    }
}
