package com.theokanning.openai;

import com.theokanning.openai.upload.UploadPart;

public class OpenAiHttpException extends RuntimeException {

    /**
     * HTTP status code
     */
    public final int statusCode;

    /**
     * OpenAI error code, for example "invalid_api_key"
     */
    public final String code;


    public final String param;

    /**
     * OpenAI error type, for example "invalid_request_error"
     * https://platform.openai.com/docs/guides/error-codes/python-library-error-types
     */
    public final String type;

    /**
     * 自动完成失败时，服务端返回的已上传分片。
     */
    public final UploadPart part;

    /**
     * 自动完成失败时，服务端返回的上传会话状态。
     */
    public final String uploadStatus;

    public OpenAiHttpException(OpenAiError error, Exception parent, int statusCode) {
        super(error.error.message, parent);
        this.statusCode = statusCode;
        this.code = error.error.code;
        this.param = error.error.param;
        this.type = error.error.type;
        this.part = error.part;
        this.uploadStatus = error.uploadStatus;
    }
}
