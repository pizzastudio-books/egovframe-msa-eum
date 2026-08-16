package kr.go.waterbill.reading;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 검침 사진 올리기.
 *
 * 검침원이 휴대폰으로 계량기와 대문 번지를 찍어 올린다. 사용량이 평소와 다르다는 민원이
 * 오면 이 사진을 화면에서 함께 확인한다.
 *
 * 사진은 서버 로컬 디스크에 쓴다. 경로가 이 파일에 문자열로 박혀 있다. 2013년에는 서버가
 * 한 대였고 디스크도 한 개였다. 3장에서 컨테이너에 넣으면 사진이 사라지고, 10장에서 파드를
 * 늘리면 올린 파드에서만 보인다.
 */
@Service
public class ReadingPhotoService {

    private static final Logger log = LoggerFactory.getLogger(ReadingPhotoService.class);

    /** 첨부 뿌리 경로. 운영 서버의 별도 디스크를 여기에 마운트해 두었다 */
    private static final String ATTACH_ROOT = "/data/attach/reading";

    /** 한 건에 사진 3장까지 */
    private static final int MAX_PHOTO_CNT = 3;

    @Resource
    private ReadingMapper readingMapper;

    /**
     * 사진을 디스크에 쓰고 경로를 남긴다.
     *
     * 디스크에 쓰다 실패해도 검침 입력은 되돌리지 않는다. 사진은 없어도 요금이 나가기
     * 때문이다. 대신 로그에만 남는다. 그래서 사진이 빠진 것을 아무도 모른다.
     */
    @Transactional
    public void savePhotos(String readYm, String custNo, MultipartFile[] files) {

        if (files == null) {
            return;
        }
        int saved = 0;
        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            if (file == null || file.isEmpty()) {
                continue;
            }
            if (saved >= MAX_PHOTO_CNT) {
                log.warn("사진이 {}장을 넘어 남은 것은 버린다: 연월={} 수용가={}",
                        new Object[]{MAX_PHOTO_CNT, readYm, custNo});
                break;
            }
            savePhoto(readYm, custNo, file);
            saved++;
        }
    }

    private void savePhoto(String readYm, String custNo, MultipartFile file) {

        // /data/attach/reading/202603/ 아래에 쓴다. 연월 디렉터리가 없으면 만든다
        File dir = new File(ATTACH_ROOT + "/" + readYm);
        if (!dir.exists()) {
            boolean made = dir.mkdirs();
            if (!made) {
                log.error("첨부 디렉터리를 만들지 못했다: {}", dir.getPath());
                return;
            }
        }

        String name = custNo + "_"
                + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date())
                + extensionOf(file.getOriginalFilename());
        File dest = new File(dir, name);

        try {
            file.transferTo(dest);

            ReadingPhotoVO photo = new ReadingPhotoVO();
            photo.setReadYm(readYm);
            photo.setCustNo(custNo);
            photo.setFilePath(dest.getPath());
            photo.setFileSize((int) file.getSize());
            readingMapper.insertPhoto(photo);

        } catch (Exception e) {
            // 예외를 삼킨다. 화면에는 저장에 성공한 것으로 나온다
            log.error("검침 사진 저장 실패: 연월=" + readYm + " 수용가=" + custNo
                    + " 경로=" + dest.getPath(), e);
        }
    }

    private String extensionOf(String fileName) {
        if (fileName == null) {
            return ".jpg";
        }
        int dot = fileName.lastIndexOf('.');
        if (dot < 0) {
            return ".jpg";
        }
        return fileName.substring(dot).toLowerCase();
    }

    public List<ReadingPhotoVO> getPhotoList(String readYm, String custNo) {
        return readingMapper.selectPhotoList(readYm, custNo);
    }

    public ReadingPhotoVO getPhoto(long photoSeq) {
        return readingMapper.selectPhoto(photoSeq);
    }
}
