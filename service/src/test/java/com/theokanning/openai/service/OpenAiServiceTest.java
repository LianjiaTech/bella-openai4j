package com.theokanning.openai.service;

import com.theokanning.openai.OpenAiHttpException;
import com.theokanning.openai.client.OpenAiApi;
import com.theokanning.openai.completion.CompletionResult;
import com.theokanning.openai.upload.CreateUploadRequest;
import com.theokanning.openai.upload.Upload;
import com.theokanning.openai.upload.UploadPart;
import io.reactivex.Single;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import okio.Buffer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import retrofit2.HttpException;
import retrofit2.Response;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class OpenAiServiceTest {

    @Test
    void assertTokenNotNull() {
        String token = null;
        assertThrows(NullPointerException.class, () -> new OpenAiService(token));
    }

    @Test
    void executeHappyPath() {
        CompletionResult expected = new CompletionResult();
        Single<CompletionResult> single = Single.just(expected);

        CompletionResult actual = OpenAiService.execute(single);
        assertEquals(expected, actual);
    }

    @Test
    void executeParseHttpError() {
        String errorBody = "{\"error\":{\"message\":\"Invalid auth token\",\"type\":\"type\",\"param\":\"param\",\"code\":\"code\"}}";
        HttpException httpException = createException(errorBody, 401);
        Single<CompletionResult> single = Single.error(httpException);

        OpenAiHttpException exception = assertThrows(OpenAiHttpException.class, () -> OpenAiService.execute(single));

        assertEquals("Invalid auth token", exception.getMessage());
        assertEquals("type", exception.type);
        assertEquals("param", exception.param);
        assertEquals("code", exception.code);
        assertEquals(401, exception.statusCode);
    }

    @Test
    void executeParseUploadFailureDetails() {
        String errorBody = "{\"error\":{\"message\":\"file already exists\",\"type\":\"invalid_request_error\",\"code\":\"file_already_exists\"},"
                + "\"part\":{\"id\":\"part_1_etag\",\"upload_id\":\"upload-1\",\"part_number\":1,\"size\":11,\"etag\":\"etag\"},"
                + "\"upload_status\":\"pending\"}";
        HttpException httpException = createException(errorBody, 409);

        OpenAiHttpException exception = assertThrows(OpenAiHttpException.class,
                () -> OpenAiService.execute(Single.error(httpException)));

        assertNotNull(exception.part);
        assertEquals("part_1_etag", exception.part.getId());
        assertEquals("upload-1", exception.part.getUploadId());
        assertEquals(Integer.valueOf(1), exception.part.getPartNumber());
        assertEquals("pending", exception.uploadStatus);
    }

    @Test
    void executeParseUnknownProperties() {
        // error body contains one unknown property and no message
        String errorBody = "{\"error\":{\"unknown\":\"Invalid auth token\",\"type\":\"type\",\"param\":\"param\",\"code\":\"code\"}}";
        HttpException httpException = createException(errorBody, 401);
        Single<CompletionResult> single = Single.error(httpException);

        OpenAiHttpException exception = assertThrows(OpenAiHttpException.class, () -> OpenAiService.execute(single));
        assertNull(exception.getMessage());
        assertEquals("type", exception.type);
        assertEquals("param", exception.param);
        assertEquals("code", exception.code);
        assertEquals(401, exception.statusCode);
    }

    @Test
    void executeNullErrorBodyThrowOriginalError() {
        // exception with a successful response creates an error without an error body
        HttpException httpException = new HttpException(Response.success(new CompletionResult()));
        Single<CompletionResult> single = Single.error(httpException);

        HttpException exception = assertThrows(HttpException.class, () -> OpenAiService.execute(single));
    }

    @Test
    void addUploadPartSendsOnlyRequestedBufferRange() throws Exception {
        OpenAiApi api = mock(OpenAiApi.class);
        UploadPart expected = new UploadPart();
        expected.setId("part-1");
        when(api.addUploadPart(eq("upload-1"), any(), any())).thenReturn(Single.just(expected));

        OpenAiService service = new OpenAiService(api);
        byte[] buffer = new byte[]{99, 10, 20, 30, 88};
        UploadPart actual = service.addUploadPart("upload-1", 1, buffer, 1, 3);

        ArgumentCaptor<MultipartBody.Part> dataPart = ArgumentCaptor.forClass(MultipartBody.Part.class);
        verify(api).addUploadPart(eq("upload-1"), any(), dataPart.capture());
        Buffer sink = new Buffer();
        dataPart.getValue().body().writeTo(sink);

        assertSame(expected, actual);
        assertEquals(3, dataPart.getValue().body().contentLength());
        assertArrayEquals(new byte[]{10, 20, 30}, sink.readByteArray());
    }

    @Test
    void addUploadPartSendsFullBufferWithIntegerTotals() throws Exception {
        OpenAiApi api = mock(OpenAiApi.class);
        UploadPart expected = new UploadPart();
        when(api.addUploadPart(eq("upload-1"), any(), any(), any(), any())).thenReturn(Single.just(expected));
        OpenAiService service = new OpenAiService(api);
        byte[] data = {10, 20, 30};

        assertSame(expected, service.addUploadPartWithTotals("upload-1", 1, data, 1, data.length));

        ArgumentCaptor<RequestBody> totals = ArgumentCaptor.forClass(RequestBody.class);
        ArgumentCaptor<MultipartBody.Part> part = ArgumentCaptor.forClass(MultipartBody.Part.class);
        verify(api).addUploadPart(eq("upload-1"), any(), totals.capture(), totals.capture(), part.capture());
        Buffer sink = new Buffer();
        totals.getAllValues().get(0).writeTo(sink);
        assertEquals("1", sink.readUtf8());
        totals.getAllValues().get(1).writeTo(sink);
        assertEquals("3", sink.readUtf8());
        part.getValue().body().writeTo(sink);
        assertArrayEquals(data, sink.readByteArray());
    }

    @Test
    void autoCompleteUploadUsesFinalPartResponse() {
        OpenAiApi api = mock(OpenAiApi.class);
        Upload upload = new Upload();
        upload.setId("upload-1");
        UploadPart pending = new UploadPart();
        pending.setId("part-1");
        UploadPart completed = new UploadPart();
        completed.setId("part-2");
        Upload result = new Upload();
        result.setStatus("completed");
        completed.setUpload(result);
        when(api.createUpload(any(CreateUploadRequest.class))).thenReturn(Single.just(upload));
        when(api.addUploadPart(eq("upload-1"), any(), any(), any(), any()))
                .thenReturn(Single.just(pending), Single.just(completed));

        CreateUploadRequest request = CreateUploadRequest.builder()
                .filename("auto.bin")
                .autoComplete(true)
                .build();
        OpenAiService service = new OpenAiService(api);

        Upload actual = service.uploadStreamInParts(request, new ByteArrayInputStream(new byte[]{1, 2}), 2, 1);

        assertSame(result, actual);
        verify(api, never()).completeUpload(any(), any());
    }

    @Test
    void autoCompleteUploadFailureCancelsUpload() {
        OpenAiApi api = mock(OpenAiApi.class);
        Upload upload = new Upload();
        upload.setId("upload-1");
        UploadPart pendingPart = new UploadPart();
        Upload pendingUpload = new Upload();
        pendingUpload.setStatus("pending");

        when(api.createUpload(any(CreateUploadRequest.class))).thenReturn(Single.just(upload));
        when(api.addUploadPart(eq("upload-1"), any(), any(), any(), any()))
                .thenReturn(Single.just(pendingPart), Single.just(pendingPart));
        when(api.getUpload(eq("upload-1"))).thenReturn(Single.just(pendingUpload));
        when(api.cancelUpload(eq("upload-1"))).thenReturn(Single.just(pendingUpload));

        CreateUploadRequest request = CreateUploadRequest.builder()
                .filename("auto.bin")
                .autoComplete(true)
                .build();
        OpenAiService service = new OpenAiService(api);

        assertThrows(IllegalStateException.class,
                () -> service.uploadStreamInParts(request, new ByteArrayInputStream(new byte[]{1, 2}), 2, 1));

        verify(api).cancelUpload(eq("upload-1"));
    }

    @Test
    void uploadStreamInPartsRejectsPartSizeLargerThanJavaArray() {
        OpenAiService service = new OpenAiService(mock(OpenAiApi.class));
        CreateUploadRequest request = CreateUploadRequest.builder().filename("large.bin").build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.uploadStreamInParts(
                        request,
                        new ByteArrayInputStream(new byte[0]),
                        0,
                        (long) Integer.MAX_VALUE + 1));

        assertEquals("partSize must not exceed " + Integer.MAX_VALUE, exception.getMessage());
    }

    private HttpException createException(String errorBody, int code) {
        ResponseBody body = ResponseBody.create(MediaType.get("application/json"), errorBody);
        Response<Void> response = Response.error(code, body);
        return new HttpException(response);
    }
}
