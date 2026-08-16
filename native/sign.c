/*
 * 전자서명 검증 모듈. 업체가 준 소스다.
 *
 * 고지서에 붙이는 서명을 만들고 검증한다. 실제 제품은 국정원 검증필 암호 모듈을
 * 쓰지만, 여기서는 같은 자리에 놓고 같은 방식으로 부르는 것만 보인다.
 *
 * 리눅스에서만 빌드된다. glibc 에 걸려 있다.
 *     gcc -shared -fPIC -o libsign.so sign.c
 */
#include <jni.h>
#include <string.h>
#include <stdlib.h>

/* 아주 단순한 검사값. 실제 제품은 여기가 암호 모듈이다. */
static unsigned int digest(const unsigned char *data, int len) {
    unsigned int h = 2166136261u;
    int i;
    for (i = 0; i < len; i++) {
        h ^= data[i];
        h *= 16777619u;
    }
    return h;
}

JNIEXPORT jbyteArray JNICALL
Java_kr_go_waterbill_notice_SignNative_sign(JNIEnv *env, jobject obj, jbyteArray data) {
    jsize len = (*env)->GetArrayLength(env, data);
    jbyte *buf = (*env)->GetByteArrayElements(env, data, NULL);
    unsigned int h = digest((unsigned char *) buf, (int) len);
    (*env)->ReleaseByteArrayElements(env, data, buf, JNI_ABORT);

    unsigned char out[4];
    out[0] = (h >> 24) & 0xff;
    out[1] = (h >> 16) & 0xff;
    out[2] = (h >> 8) & 0xff;
    out[3] = h & 0xff;

    jbyteArray result = (*env)->NewByteArray(env, 4);
    (*env)->SetByteArrayRegion(env, result, 0, 4, (jbyte *) out);
    return result;
}

JNIEXPORT jboolean JNICALL
Java_kr_go_waterbill_notice_SignNative_verify(JNIEnv *env, jobject obj,
                                              jbyteArray data, jbyteArray sign) {
    jsize slen = (*env)->GetArrayLength(env, sign);
    if (slen != 4) {
        return JNI_FALSE;
    }
    jbyteArray made = Java_kr_go_waterbill_notice_SignNative_sign(env, obj, data);
    jbyte *a = (*env)->GetByteArrayElements(env, made, NULL);
    jbyte *b = (*env)->GetByteArrayElements(env, sign, NULL);
    jboolean same = (memcmp(a, b, 4) == 0) ? JNI_TRUE : JNI_FALSE;
    (*env)->ReleaseByteArrayElements(env, made, a, JNI_ABORT);
    (*env)->ReleaseByteArrayElements(env, sign, b, JNI_ABORT);
    return same;
}
