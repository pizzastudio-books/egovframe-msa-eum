package kr.go.waterbill.reading;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.annotation.Resource;
import kr.go.waterbill.common.AttachStore;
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
 * 사진은 서버 로컬 디스크에 쓴다. 경로가 이 파일에 문자열로 하드코딩되어 있다. 2013년에는 서버가
 * 한 대였고 디스크도 한 개였다. 3장에서 컨테이너에 넣으면 사진이 사라지고, 10장에서 파드를
 * 늘리면 올린 파드에서만 보인다.
 */
@Service
public class ReadingPhotoService {

    private static final Logger log = LoggerFactory.getLogger(ReadingPhotoService.class);

    /**
     * 첨부 키의 앞머리. 10.4절 전에는 서버 디스크 경로 /data/attach/reading 이었다.
     * 지금은 객체 저장소 안의 키다. 디렉터리가 아니라 이름의 일부다.
     */
    private static final String KEY_PREFIX = "reading";

    /** 한 건에 사진 3장까지 */
    private static final int MAX_PHOTO_CNT = 3;

    @Resource
    private ReadingMapper readingMapper;

    @Resource
    private AttachStore attachStore;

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

        // reading/202603/0800003000_20260817083114531.png
        // 폴더를 만드는 단계가 없다. 키에 슬래시가 들어갈 뿐이다.
        String key = KEY_PREFIX + "/" + readYm + "/" + custNo + "_"
                + new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date())
                + extensionOf(file.getOriginalFilename());

        try {
            attachStore.put(key, file.getBytes(), file.getContentType());

            ReadingPhotoVO photo = new ReadingPhotoVO();
            photo.setReadYm(readYm);
            photo.setCustNo(custNo);
            photo.setFilePath(key);
            photo.setFileSize((int) file.getSize());
            readingMapper.insertPhoto(photo);

        } catch (Exception e) {
            // 예외를 삼킨다. 화면에는 저장에 성공한 것으로 나온다
            log.error("검침 사진 저장 실패: 연월=" + readYm + " 수용가=" + custNo
                    + " 키=" + key, e);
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
