package kr.go.waterbill.reading;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 검침 사진. tb_reading_photo 다.
 *
 * 검침원이 계량기와 대문 번지를 찍어 올린다. 사용량 다툼이 생기면 이 사진이 근거가 된다.
 * 실물은 서버 로컬 디스크의 /data/attach/reading 아래에 있고 여기에는 경로만 남는다.
 * 서버가 한 대여서 이렇게 만들었다. 10장에서 파드를 늘리면 반만 보이는 사고가 난다.
 */
public class ReadingPhotoVO {

    private long photoSeq;
    private String readYm;
    private String custNo;
    private String filePath;
    private int fileSize;
    private Date regDt;

    /** 화면에 찍을 등록 시각 */
    public String getRegDtText() {
        if (regDt == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(regDt);
    }

    public long getPhotoSeq() { return photoSeq; }
    public void setPhotoSeq(long photoSeq) { this.photoSeq = photoSeq; }
    public String getReadYm() { return readYm; }
    public void setReadYm(String readYm) { this.readYm = readYm; }
    public String getCustNo() { return custNo; }
    public void setCustNo(String custNo) { this.custNo = custNo; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public int getFileSize() { return fileSize; }
    public void setFileSize(int fileSize) { this.fileSize = fileSize; }
    public Date getRegDt() { return regDt; }
    public void setRegDt(Date regDt) { this.regDt = regDt; }
}
