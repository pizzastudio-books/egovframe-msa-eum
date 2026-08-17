package kr.go.waterbill.notice;

/**
 * 전자서명 검증 모듈.
 *
 * 2014년에 행정전자서명 연계를 넣으면서 만들었다. 실제 계산은 C 로 만든
 * libsign.so 가 한다. 서버에 /opt/sign/lib/libsign.so 를 놓고 톰캣 실행 옵션에
 * -Djava.library.path=/opt/sign/lib 을 준다.
 *
 * 그 파일이 없으면 클래스를 읽는 시점에 UnsatisfiedLinkError 가 난다.
 * 컨테이너 이미지에 이 파일을 넣지 않으면 바로 걸린다. 4장에서 다뤘다.
 *
 * 18 장에서 이 클래스를 별도 서비스로 옮겼다. 본체에는 이제 이 파일이 없다.
 * 본체 이미지가 아키텍처에 안 묶이고, 모듈을 판올림할 때 본체를 다시 안 만든다.
 *
 * ★ 패키지와 클래스 이름을 그대로 둔다. libsign.so 가 내보내는 함수 이름이
 *   Java_kr_go_waterbill_notice_SignNative_sign 이기 때문이다. 패키지를 바꾸면
 *   그 이름이 안 맞아 UnsatisfiedLinkError 가 난다. 업체가 준 파일이라 우리가
 *   다시 빌드할 수 없다.
 */
public class SignNative {

    static {
        System.loadLibrary("sign");
    }

    /** 원문에 서명한 값을 돌려준다. */
    public native byte[] sign(byte[] data);

    /** 원문과 서명 값이 맞는지 확인한다. */
    public native boolean verify(byte[] data, byte[] signValue);
}
