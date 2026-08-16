package kr.go.waterbill.notice;

/**
 * 전자서명 검증 모듈.
 *
 * 2014년에 행정전자서명 연계를 넣으면서 만들었다. 실제 계산은 C 로 만든
 * libsign.so 가 한다. 서버에 /opt/sign/lib/libsign.so 를 놓고 톰캣 실행 옵션에
 * -Djava.library.path=/opt/sign/lib 을 준다.
 *
 * 그 파일이 없으면 클래스를 읽는 시점에 UnsatisfiedLinkError 가 난다.
 * 컨테이너 이미지에 이 파일을 넣지 않으면 바로 걸린다. 4장에서 다룬다.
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
