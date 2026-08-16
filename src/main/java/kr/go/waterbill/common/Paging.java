package kr.go.waterbill.common;

import java.io.Serializable;

/** 목록 화면의 쪽 분할. 오라클 ROWNUM 으로 만들었던 것을 옮겼다. */
public class Paging implements Serializable {

    // 10.3절. PaymentSearchVO 가 이것을 물려받아 세션에 담긴다.
    private static final long serialVersionUID = 1L;

    private int page = 1;
    private int size = 20;
    private int totalCount;

    public int getOffset() {
        return (page - 1) * size;
    }

    public int getTotalPage() {
        if (size == 0) {
            return 1;
        }
        return (totalCount + size - 1) / size;
    }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page < 1 ? 1 : page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
}
