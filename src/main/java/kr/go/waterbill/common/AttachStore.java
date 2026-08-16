package kr.go.waterbill.common;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;

/**
 * 첨부 보관소.
 *
 * 10.4 절에서 넣었다. 그 전까지 첨부는 서버 로컬 디스크의 /data/attach 아래에 있었고,
 * 경로가 자바 코드 6 곳에 상수로 박혀 있었다. 파드가 2 개가 되자 검침 사진 13 장이
 * 8 장과 5 장으로 갈렸다.
 *
 * 여기서 다루는 것은 파일이 아니라 키와 바이트다. mkdirs 도 없고 File 도 없다.
 * 그래서 어느 파드에서 부르든 같은 것이 나온다.
 */
@Component
public class AttachStore {

    private static final Logger log = LoggerFactory.getLogger(AttachStore.class);

    @Value("${object.endpoint}")
    private String endpoint;

    @Value("${object.bucket}")
    private String bucket;

    @Value("${object.access.key}")
    private String accessKey;

    @Value("${object.secret.key}")
    private String secretKey;

    private AmazonS3 s3;

    @PostConstruct
    public void init() {
        ClientConfiguration conf = new ClientConfiguration();
        conf.setConnectionTimeout(3000);
        conf.setSocketTimeout(10000);

        s3 = AmazonS3ClientBuilder.standard()
                .withEndpointConfiguration(
                        new AwsClientBuilder.EndpointConfiguration(endpoint, "kr-local"))
                .withCredentials(new AWSStaticCredentialsProvider(
                        new BasicAWSCredentials(accessKey, secretKey)))
                .withClientConfiguration(conf)
                // 이름을 호스트 앞에 붙이는 방식은 사설 저장소에서 안 통한다
                .withPathStyleAccessEnabled(true)
                .build();

        if (!s3.doesBucketExistV2(bucket)) {
            s3.createBucket(bucket);
            log.info("첨부 보관함을 만들었습니다: {}", bucket);
        }
    }

    /** 키에 바이트를 쓴다. 같은 키면 덮어쓴다. */
    public void put(String key, byte[] body, String contentType) {
        ObjectMetadata meta = new ObjectMetadata();
        meta.setContentLength(body.length);
        if (contentType != null) {
            meta.setContentType(contentType);
        }
        s3.putObject(bucket, key, new ByteArrayInputStream(body), meta);
    }

    /** 키의 바이트를 읽는다. 없으면 null 이다. */
    public byte[] get(String key) {
        S3Object object = null;
        try {
            object = s3.getObject(bucket, key);
            return IOUtils.toByteArray(object.getObjectContent());
        } catch (Exception e) {
            log.warn("첨부를 읽지 못했습니다. 키 {}", key, e);
            return null;
        } finally {
            if (object != null) {
                try {
                    object.close();
                } catch (IOException ignore) {
                    // 닫기 실패는 읽기 결과에 영향이 없다
                }
            }
        }
    }

    public boolean exists(String key) {
        return s3.doesObjectExist(bucket, key);
    }

    public void delete(String key) {
        s3.deleteObject(bucket, key);
    }

    /** 스트림으로 받는다. 큰 파일을 화면으로 내보낼 때 쓴다. */
    public InputStream open(String key) {
        return s3.getObject(bucket, key).getObjectContent();
    }
}
