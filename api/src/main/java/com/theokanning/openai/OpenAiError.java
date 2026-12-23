package com.theokanning.openai;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.theokanning.openai.upload.UploadPart;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents the error body when an OpenAI request fails
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpenAiError {

    public OpenAiErrorDetails error;

    /**
     * Backward-compatible constructor for standard OpenAI error responses.
     */
    public OpenAiError(OpenAiErrorDetails error) {
        this.error = error;
    }

    /**
     * 自动完成失败时，服务端返回的已上传分片。
     */
    public UploadPart part;

    /**
     * 自动完成失败时，服务端返回的上传会话状态。
     */
    @JsonProperty("upload_status")
    public String uploadStatus;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OpenAiErrorDetails {
        /**
         * Human-readable error message
         */
        String message;

        /**
         * OpenAI error type, for example "invalid_request_error"
         * https://platform.openai.com/docs/guides/error-codes/python-library-error-types
         */
        String type;

        String param;

        /**
         * OpenAI error code, for example "invalid_api_key"
         */
        String code;
    }
}
