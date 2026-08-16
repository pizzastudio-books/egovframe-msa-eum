package kr.go.waterbill.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 공통코드 조회.
 *
 * 프로세스 안 맵에 담아 둔다. 서버가 한 대일 때 만든 방식이라, 코드를 고치면
 * 서버를 다시 실행해야 반영된다. 10장에서 프로세스가 여럿이 되면 문제가 된다.
 */
@Service
public class CodeService {

    @Resource
    private CodeMapper codeMapper;

    private final Map<String, List<CodeVO>> cache = new HashMap<String, List<CodeVO>>();

    public List<CodeVO> getCodeList(String grpCd) {
        List<CodeVO> list = cache.get(grpCd);
        if (list == null) {
            list = codeMapper.selectByGroup(grpCd);
            cache.put(grpCd, list);
        }
        return list;
    }

    public String getCodeName(String grpCd, String cd) {
        if (cd == null) {
            return "";
        }
        for (CodeVO code : getCodeList(grpCd)) {
            if (cd.equals(code.getCd())) {
                return code.getCdNm();
            }
        }
        return cd;
    }

    public void clearCache() {
        cache.clear();
    }
}
