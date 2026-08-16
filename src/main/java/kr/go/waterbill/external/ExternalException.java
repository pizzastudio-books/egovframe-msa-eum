package kr.go.waterbill.external;

/** 외부 연계 호출이 실패했을 때 낸다. */
public class ExternalException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String target;

    public ExternalException(String target, String message) {
        super(message);
        this.target = target;
    }

    public ExternalException(String target, String message, Throwable cause) {
        super(message, cause);
        this.target = target;
    }

    public String getTarget() { return target; }
}
