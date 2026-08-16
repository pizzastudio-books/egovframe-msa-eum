package kr.go.waterbill.common;

/** 목록 화면의 쪽 나누기. 오라클 ROWNUM 으로 만들었던 것을 옮겼다. */
public class Paging {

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
