package com.theokanning.openai.client;

import com.theokanning.openai.DeleteResult;
import com.theokanning.openai.OpenAiResponse;
import com.theokanning.openai.assistants.assistant.Assistant;
import com.theokanning.openai.assistants.assistant.AssistantRequest;
import com.theokanning.openai.assistants.assistant.ModifyAssistantRequest;
import com.theokanning.openai.assistants.assistant.VectorStoreFileRequest;
import com.theokanning.openai.assistants.message.Message;
import com.theokanning.openai.assistants.message.MessageRequest;
import com.theokanning.openai.assistants.message.ModifyMessageRequest;
import com.theokanning.openai.assistants.run.*;
import com.theokanning.openai.assistants.run_step.RunStep;
import com.theokanning.openai.assistants.thread.Thread;
import com.theokanning.openai.assistants.thread.ThreadRequest;
import com.theokanning.openai.assistants.vector_store.ModifyVectorStoreRequest;
import com.theokanning.openai.assistants.vector_store.VectorStore;
import com.theokanning.openai.assistants.vector_store.VectorStoreRequest;
import com.theokanning.openai.assistants.vector_store_file.VectorStoreFile;
import com.theokanning.openai.assistants.vector_store_file_batch.VectorStoreFilesBatch;
import com.theokanning.openai.assistants.vector_store_file_batch.VectorStoreFilesBatchRequest;
import com.theokanning.openai.audio.CreateSpeechRequest;
import com.theokanning.openai.audio.TranscriptionResult;
import com.theokanning.openai.audio.TranslationResult;
import com.theokanning.openai.batch.Batch;
import com.theokanning.openai.batch.BatchRequest;
import com.theokanning.openai.billing.BillingUsage;
import com.theokanning.openai.billing.Subscription;
import com.theokanning.openai.completion.CompletionRequest;
import com.theokanning.openai.completion.CompletionResult;
import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.embedding.EmbeddingRequest;
import com.theokanning.openai.embedding.EmbeddingResult;
import com.theokanning.openai.file.*;
import com.theokanning.openai.fine_tuning.FineTuningEvent;
import com.theokanning.openai.fine_tuning.FineTuningJob;
import com.theokanning.openai.fine_tuning.FineTuningJobCheckpoint;
import com.theokanning.openai.fine_tuning.FineTuningJobRequest;
import com.theokanning.openai.image.CreateImageRequest;
import com.theokanning.openai.image.ImageResult;
import com.theokanning.openai.model.Model;
import com.theokanning.openai.moderation.ModerationRequest;
import com.theokanning.openai.moderation.ModerationResult;
import com.theokanning.openai.queue.EventbusConfig;
import com.theokanning.openai.queue.Queue;
import com.theokanning.openai.queue.Register;
import com.theokanning.openai.queue.Put;
import com.theokanning.openai.queue.Take;
import com.theokanning.openai.queue.Task;
import com.theokanning.openai.upload.CompleteUploadRequest;
import com.theokanning.openai.upload.CreateUploadRequest;
import com.theokanning.openai.upload.Upload;
import com.theokanning.openai.upload.UploadPart;
import com.theokanning.openai.web.WebCrawlRequest;
import com.theokanning.openai.web.WebCrawlResponse;
import com.theokanning.openai.web.WebExtractRequest;
import com.theokanning.openai.web.WebExtractResponse;
import com.theokanning.openai.web.WebSearchRequest;
import com.theokanning.openai.web.WebSearchResponse;
import io.reactivex.Single;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface OpenAiApi {

    @GET("models")
    Single<OpenAiResponse<Model>> listModels();

    @GET("models/{model_id}")
    Single<Model> getModel(@Path("model_id") String modelId);

    @POST("completions")
    @Deprecated
    Single<CompletionResult> createCompletion(@Body CompletionRequest request);

    @Streaming
    @POST("completions")
    @Deprecated
    Call<ResponseBody> createCompletionStream(@Body CompletionRequest request);

    @POST("chat/completions")
    Single<ChatCompletionResult> createChatCompletion(@Body ChatCompletionRequest request);

    @Streaming
    @POST("chat/completions")
    Call<ResponseBody> createChatCompletionStream(@Body ChatCompletionRequest request);


    @POST("embeddings")
    Single<EmbeddingResult> createEmbeddings(@Body EmbeddingRequest request);


    // --- File upload ---

    @Multipart
    @POST("files")
    Single<File> uploadFile(@Part("purpose") RequestBody purpose,
                            @Part MultipartBody.Part file);

    @Multipart
    @POST("files")
    Single<File> uploadFile(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                            @Part("purpose") RequestBody purpose,
                            @Part MultipartBody.Part file);

    @Multipart
    @POST("files")
    Single<File> uploadFile(@Part("purpose") RequestBody purpose,
                            @Part MultipartBody.Part file,
                            @Part("metadata") RequestBody metadata,
                            @Part("get_url") RequestBody getUrl,
                            @Part("expires") RequestBody expires,
                            @Part("ancestor_id") RequestBody ancestorId,
                            @Part("overwrite") RequestBody overwrite,
                            @Part("description") RequestBody description,
                            @Part("cities") RequestBody cities,
                            @Part("tags") RequestBody tags);

    @Multipart
    @POST("files")
    Single<File> uploadFile(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                            @Part("purpose") RequestBody purpose,
                            @Part MultipartBody.Part file,
                            @Part("metadata") RequestBody metadata,
                            @Part("get_url") RequestBody getUrl,
                            @Part("expires") RequestBody expires,
                            @Part("ancestor_id") RequestBody ancestorId,
                            @Part("overwrite") RequestBody overwrite,
                            @Part("description") RequestBody description,
                            @Part("cities") RequestBody cities,
                            @Part("tags") RequestBody tags);

    /**
     * Import an existing object-storage object as a file node.
     *
     * @param request object path, file metadata, target space and directory
     * @return the imported file
     */
    @POST("files/import")
    Single<File> importFile(@Body FileImportRequest request);

    // --- File list ---

    @GET("files")
    Single<OpenAiResponse<File>> listFiles();

    @GET("files")
    Single<OpenAiResponse<File>> listFiles(@Header("X-BELLA-SPACE-CODE") String spaceCode);

    @GET("files")
    Single<OpenAiResponse<File>> listFiles(@QueryMap Map<String, Object> queryMap);

    @GET("files")
    Single<OpenAiResponse<File>> listFiles(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                                           @QueryMap Map<String, Object> queryMap);

    @POST("files/list")
    Single<List<File>> listFiles(@Body FileListRequest request);

    // --- File CRUD ---

    @DELETE("files/{file_id}")
    Single<DeleteResult> deleteFile(@Path("file_id") String fileId);

    @GET("files/{file_id}")
    Single<File> retrieveFile(@Path("file_id") String fileId);

    @GET("files/{file_id}")
    Single<File> retrieveFile(@Path("file_id") String fileId,
                              @Query("get_url") Boolean getUrl,
                              @Query("expires") Long expires);

    @POST("files/{file_id}/rename")
    Single<File> renameFile(@Path("file_id") String fileId, @Query("filename") String filename);

    @POST("files/{file_id}/rename")
    Single<File> renameFile(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                            @Path("file_id") String fileId,
                            @Query("filename") String filename);

    @Multipart
    @PUT("files")
    Single<File> updateFileContent(@Part("file_id") RequestBody fileId, @Part MultipartBody.Part file);

    // --- File content & URL ---

    @Streaming
    @GET("files/{file_id}/content")
    Single<ResponseBody> retrieveFileContent(@Path("file_id") String fileId);

    @GET("files/{file_id}/url")
    Single<FileUrl> retrieveFileUrl(@Path("file_id") String fileId);

    @GET("files/{file_id}/url")
    Single<FileUrl> retrieveFileUrl(@Path("file_id") String fileId, @Query("expires") Long expires);

    @GET("files/{file_id}/preview_url")
    Single<FileUrl> retrievePreviewUrl(@Path("file_id") String fileId, @Query("expires") Long expires);

    // --- DOM Tree ---

    @Streaming
    @GET("files/{file_id}/dom-tree/content")
    Single<ResponseBody> retrieveDomTreeContent(@Path("file_id") String fileId);

    @GET("files/{file_id}/dom-tree/url")
    Single<FileUrl> retrieveDomTreeUrl(@Path("file_id") String fileId, @Query("expires") Long expires);

    @Multipart
    @POST("files/dom-tree")
    Single<File> uploadDomTree(@Part("file_id") RequestBody fileId, @Part MultipartBody.Part file);

    @Multipart
    @POST("files/dom-tree")
    Single<File> uploadDomTree(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                               @Part("file_id") RequestBody fileId,
                               @Part MultipartBody.Part file);

    @POST("files/dom-tree/json")
    Single<File> uploadDomTreeJson(@Body DomTreeJsonRequest request);

    @POST("files/dom-tree/json")
    Single<File> uploadDomTreeJson(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                                   @Body DomTreeJsonRequest request);

    // --- Uploads (large file multipart upload) ---

    @POST("uploads")
    Single<Upload> createUpload(@Body CreateUploadRequest request);

    @POST("uploads")
    Single<Upload> createUpload(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                                @Body CreateUploadRequest request);

    @Multipart
    @POST("uploads/{upload_id}/parts")
    Single<UploadPart> addUploadPart(@Path("upload_id") String uploadId,
                                     @Part("part_number") RequestBody partNumber,
                                     @Part MultipartBody.Part data);

    @Multipart
    @POST("uploads/{upload_id}/parts")
    Single<UploadPart> addUploadPart(@Path("upload_id") String uploadId,
                                     @Part("part_number") RequestBody partNumber,
                                     @Part("total_parts") RequestBody totalParts,
                                     @Part("total_bytes") RequestBody totalBytes,
                                     @Part MultipartBody.Part data);

    @GET("uploads/{upload_id}")
    Single<Upload> getUpload(@Path("upload_id") String uploadId);

    @POST("uploads/{upload_id}/complete")
    Single<Upload> completeUpload(@Path("upload_id") String uploadId,
                                  @Body CompleteUploadRequest request);

    @POST("uploads/{upload_id}/cancel")
    Single<Upload> cancelUpload(@Path("upload_id") String uploadId);

    @GET("uploads/{upload_id}/parts")
    Single<OpenAiResponse<UploadPart>> listUploadParts(@Path("upload_id") String uploadId);

    // --- PDF ---

    @Multipart
    @POST("files/pdf")
    Single<File> uploadPdf(@Part("file_id") RequestBody fileId, @Part MultipartBody.Part file);

    @Multipart
    @POST("files/pdf")
    Single<File> uploadPdf(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                           @Part("file_id") RequestBody fileId,
                           @Part MultipartBody.Part file);

    // --- Progress ---

    @POST("files/{file_id}/progress/{progress_name}")
    Single<Progress> updateProgress(@Path("file_id") String fileId,
                                    @Path("progress_name") String progressName,
                                    @Body ProgressUpdateRequest request);

    @GET("files/{file_id}/progress")
    Single<Progress> retrieveProgress(@Path("file_id") String fileId,
                                      @Query("progress_name") String progressName);

    // --- Crop image ---

    @POST("files/crop-image")
    Single<FileCropResponse> cropImage(@Body FileCropRequest request);

    // --- Directory & Resource ---

    @POST("files/mkdir")
    Single<File> createDirectory(@Body MkdirRequest request);

    @POST("files/mkdir")
    Single<File> createDirectory(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                                 @Body MkdirRequest request);

    @POST("files/resources")
    Single<File> createResource(@Body CreateResourceRequest request);

    @POST("files/resources")
    Single<File> createResource(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                                @Body CreateResourceRequest request);

    // --- Find & Info ---

    @GET("files/find")
    Single<OpenAiResponse<File>> findFiles(@QueryMap Map<String, Object> queryMap);

    /**
     * Count file nodes in a space or under a directory.
     *
     * @param spaceCode   optional space code; required when {@code ancestorId} is omitted
     * @param ancestorId  optional directory ID; when provided, only direct child nodes are counted
     * @return counts grouped by file, directory and resource node types
     */
    @GET("files/count")
    Single<FileNodeCount> countFiles(@Query("space_code") String spaceCode,
                                     @Query("ancestor_id") String ancestorId);

    @GET("files/{file_id}/info")
    Single<File> retrieveFileInfo(@Path("file_id") String fileId);

    // --- Update metadata ---

    /**
     * Update file or directory metadata.
     *
     * @param fileId  file or directory ID
     * @param request metadata update request
     * @return the updated file or directory
     */
    @PUT("files/{file_id}/metadata")
    Single<File> updateFileMetadata(@Path("file_id") String fileId,
                                    @Body FileMetadataUpdateRequest request);

    /**
     * Update file or directory creator information.
     *
     * @param fileId  file or directory ID
     * @param request creator fields to update; at least one field is required
     * @return the updated file or directory
     */
    @PUT("files/{file_id}/creator")
    Single<File> updateFileCreator(@Path("file_id") String fileId,
                                   @Body FileCreatorUpdateRequest request);

    @PUT("files/{file_id}/description")
    Single<File> updateFileDescription(@Path("file_id") String fileId,
                                       @Body FileDescriptionUpdateRequest request);

    @PUT("files/{file_id}/cities")
    Single<File> updateFileCities(@Path("file_id") String fileId,
                                  @Body FileCitiesUpdateRequest request);

    @PUT("files/{file_id}/tags")
    Single<File> updateFileTags(@Path("file_id") String fileId,
                                @Body FileTagsUpdateRequest request);

    // --- Exists, Move, Page, Ancestor IDs ---

    @GET("files/exists")
    Single<FileExistsResponse> fileExists(@QueryMap Map<String, Object> queryMap);

    /**
     * Move a file or directory within or across spaces.
     *
     * <p>Use {@code target_space_code} in the request body for the target space.
     * It is required when moving across spaces to a target-space root.</p>
     *
     * @param request file ID, target directory and optional target space
     * @return the moved file or directory
     */
    @POST("files/move")
    Single<File> moveFile(@Body FileMoveRequest request);

    /**
     * Move a file or directory within or across spaces with a legacy space header.
     *
     * <p>The target space is still expressed by {@code target_space_code} in the
     * request body.</p>
     *
     * @param spaceCode legacy space header value
     * @param request   file ID, target directory and optional target space
     * @return the moved file or directory
     */
    @POST("files/move")
    Single<File> moveFile(@Header("X-BELLA-SPACE-CODE") String spaceCode,
                          @Body FileMoveRequest request);

    @POST("files/page")
    Single<FilePage> pageFiles(@Body PageFilesRequest request);

    @POST("files/ancestor-ids")
    Single<Map<String, List<String>>> getFileAncestorIds(@Body FileAncestorIdsRequest request);

    @POST("fine_tuning/jobs")
    Single<FineTuningJob> createFineTuningJob(@Body FineTuningJobRequest request);

    @GET("fine_tuning/jobs")
    Single<OpenAiResponse<FineTuningJob>> listFineTuningJobs();

    @GET("fine_tuning/jobs/{fine_tuning_job_id}")
    Single<FineTuningJob> retrieveFineTuningJob(@Path("fine_tuning_job_id") String fineTuningJobId);

    @POST("fine_tuning/jobs/{fine_tuning_job_id}/cancel")
    Single<FineTuningJob> cancelFineTuningJob(@Path("fine_tuning_job_id") String fineTuningJobId);

    @GET("fine_tuning/jobs/{fine_tuning_job_id}/events")
    Single<OpenAiResponse<FineTuningEvent>> listFineTuningJobEvents(@Path("fine_tuning_job_id") String fineTuningJobId);

    //List fine-tuning checkpoints
    @GET("fine_tuning/jobs/{fine_tuning_job_id}/checkpoints")
    Single<OpenAiResponse<FineTuningJobCheckpoint>> listFineTuningCheckpoints(@Path("fine_tuning_job_id") String fineTuningJobId);

    @DELETE("models/{fine_tune_id}")
    Single<DeleteResult> deleteFineTune(@Path("fine_tune_id") String fineTuneId);

    @POST("images/generations")
    Single<ImageResult> createImage(@Body CreateImageRequest request);

    @POST("images/edits")
    Single<ImageResult> createImageEdit(@Body RequestBody requestBody);

    @POST("images/variations")
    Single<ImageResult> createImageVariation(@Body RequestBody requestBody);

    @POST("audio/transcriptions")
    Single<TranscriptionResult> createTranscription(@Body RequestBody requestBody);

    @POST("audio/translations")
    Single<TranslationResult> createTranslation(@Body RequestBody requestBody);

    @POST("audio/speech")
    Single<ResponseBody> createSpeech(@Body CreateSpeechRequest requestBody);

    @POST("moderations")
    Single<ModerationResult> createModeration(@Body ModerationRequest request);

    /**
     * Account information inquiry: It contains total amount (in US dollars) and other information.
     *
     * @return
     */
    @Deprecated
    @GET("dashboard/billing/subscription")
    Single<Subscription> subscription();

    /**
     * Account call interface consumption amount inquiry.
     * totalUsage = Total amount used by the account (in US cents).
     *
     * @param starDate
     * @param endDate
     * @return Consumption amount information.
     */
    @Deprecated
    @GET("dashboard/billing/usage")
    Single<BillingUsage> billingUsage(@Query("start_date") LocalDate starDate, @Query("end_date") LocalDate endDate);

    /*assistant start */

    @Headers({"OpenAI-Beta: assistants=v2"})
    @POST("assistants")
    Single<Assistant> createAssistant(@Body AssistantRequest request);


    @Headers({"OpenAI-Beta: assistants=v2"})
    @GET("assistants")
    Single<OpenAiResponse<Assistant>> listAssistants(@QueryMap Map<String, Object> filterRequest);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @GET("assistants/{assistant_id}")
    Single<Assistant> retrieveAssistant(@Path("assistant_id") String assistantId);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @POST("assistants/{assistant_id}")
    Single<Assistant> modifyAssistant(@Path("assistant_id") String assistantId, @Body ModifyAssistantRequest request);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @DELETE("assistants/{assistant_id}")
    Single<DeleteResult> deleteAssistant(@Path("assistant_id") String assistantId);


    @Headers({"OpenAI-Beta: assistants=v2"})
    @POST("threads")
    Single<Thread> createThread(@Body ThreadRequest request);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @GET("threads/{thread_id}")
    Single<Thread> retrieveThread(@Path("thread_id") String threadId);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @POST("threads/{thread_id}")
    Single<Thread> modifyThread(@Path("thread_id") String threadId, @Body ThreadRequest request);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @DELETE("threads/{thread_id}")
    Single<DeleteResult> deleteThread(@Path("thread_id") String threadId);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @POST("threads/{thread_id}/messages")
    Single<Message> createMessage(@Path("thread_id") String threadId, @Body MessageRequest request);


    @Headers({"OpenAI-Beta: assistants=v2"})
    @GET("threads/{thread_id}/messages")
    Single<OpenAiResponse<Message>> listMessages(@Path("thread_id") String threadId, @QueryMap Map<String, Object> filterRequest);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @GET("threads/{thread_id}/messages/{message_id}")
    Single<Message> retrieveMessage(@Path("thread_id") String threadId, @Path("message_id") String messageId);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @POST("threads/{thread_id}/messages/{message_id}")
    Single<Message> modifyMessage(@Path("thread_id") String threadId, @Path("message_id") String messageId, @Body ModifyMessageRequest request);

    @Headers({"OpenAI-Beta: assistants=v2"})
    @DELETE("threads/{thread_id}/messages/{message_id}")
    Single<DeleteResult> deleteMessage(@Path("thread_id") String threadId, @Path("message_id") String messageId);


    @Headers("OpenAI-Beta: assistants=v2")
    @POST("threads/{thread_id}/runs")
    Single<Run> createRun(@Path("thread_id") String threadId, @Body RunCreateRequest runCreateRequest);

    @Streaming
    @Headers("OpenAI-Beta: assistants=v2")
    @POST("threads/{thread_id}/runs")
    Call<ResponseBody> createRunStream(@Path("thread_id") String threadId, @Body RunCreateRequest runCreateRequest);

    /**
     * Create a thread and run it in one request.
     */
    @Headers("OpenAI-Beta: assistants=v2")
    @POST("threads/runs")
    Single<Run> createThreadAndRun(@Body CreateThreadAndRunRequest createThreadAndRunRequest);

    @Streaming
    @Headers("OpenAI-Beta: assistants=v2")
    @POST("threads/runs")
    Call<ResponseBody> createThreadAndRunStream(@Body CreateThreadAndRunRequest createThreadAndRunRequest);



    @Headers("OpenAI-Beta: assistants=v2")
    @GET("threads/{thread_id}/runs")
    Single<OpenAiResponse<Run>> listRuns(@Path("thread_id") String threadId, @QueryMap Map<String, String> listSearchParameters);


    @Headers("OpenAI-Beta: assistants=v2")
    @GET("threads/{thread_id}/runs/{run_id}")
    Single<Run> retrieveRun(@Path("thread_id") String threadId, @Path("run_id") String runId);

    @Headers("OpenAI-Beta: assistants=v2")
    @POST("threads/{thread_id}/runs/{run_id}")
    Single<Run> modifyRun(@Path("thread_id") String threadId, @Path("run_id") String runId, @Body ModifyRunRequest modifyRunRequest);

    /**
     * When a run has the status: "requires_action" and required_action.type is submit_tool_outputs,
     * this endpoint can be used to submit the outputs from the tool calls once they're all completed.
     * All outputs must be submitted in a single request.
     */
    @Headers("OpenAI-Beta: assistants=v2")
    @POST("threads/{thread_id}/runs/{run_id}/submit_tool_outputs")
    Single<Run> submitToolOutputs(@Path("thread_id") String threadId, @Path("run_id") String runId, @Body SubmitToolOutputsRequest submitToolOutputsRequest);

    @Streaming
    @Headers("OpenAI-Beta: assistants=v2")
    @POST("threads/{thread_id}/runs/{run_id}/submit_tool_outputs")
    Call<ResponseBody> submitToolOutputsStream(@Path("thread_id") String threadId, @Path("run_id") String runId, @Body SubmitToolOutputsRequest submitToolOutputsRequest);


    @Headers("OpenAI-Beta: assistants=v2")
    @POST("threads/{thread_id}/runs/{run_id}/cancel")
    Single<Run> cancelRun(@Path("thread_id") String threadId, @Path("run_id") String runId);


    /**
     * Represents the steps (model and tool calls) taken during the run.
     */
    @Headers("OpenAI-Beta: assistants=v2")
    @GET("threads/{thread_id}/runs/{run_id}/steps")
    Single<OpenAiResponse<RunStep>> listRunSteps(@Path("thread_id") String threadId, @Path("run_id") String runId, @QueryMap Map<String, String> listSearchParameters);

    @Headers("OpenAI-Beta: assistants=v2")
    @GET("threads/{thread_id}/runs/{run_id}/steps/{step_id}")
    Single<RunStep> retrieveRunStep(@Path("thread_id") String threadId, @Path("run_id") String runId, @Path("step_id") String stepId);


    @Headers("OpenAI-Beta: assistants=v2")
    @POST("vector_stores")
    Single<VectorStore> createVectorStore(@Body VectorStoreRequest request);

    @Headers("OpenAI-Beta: assistants=v2")
    @GET("vector_stores")
    Single<OpenAiResponse<VectorStore>> listVectorStores(@QueryMap Map<String, Object> filterRequest);

    @Headers("OpenAI-Beta: assistants=v2")
    @GET("vector_stores/{vector_store_id}")
    Single<VectorStore> retrieveVectorStore(@Path("vector_store_id") String vectorStoreId);

    @Headers("OpenAI-Beta: assistants=v2")
    @POST("vector_stores/{vector_store_id}")
    Single<VectorStore> modifyVectorStore(@Path("vector_store_id") String vectorStoreId, @Body ModifyVectorStoreRequest request);

    @Headers("OpenAI-Beta: assistants=v2")
    @DELETE("vector_stores/{vector_store_id}")
    Single<DeleteResult> deleteVectorStore(@Path("vector_store_id") String vectorStoreId);

    /**
     * Vector store files represent files inside a vector store.
     */
    @Headers("OpenAI-Beta: assistants=v2")
    @POST("vector_stores/{vector_store_id}/files")
    Single<VectorStoreFile> createVectorStoreFile(@Path("vector_store_id") String vectorStoreId, @Body VectorStoreFileRequest fileRequest);

    @Headers("OpenAI-Beta: assistants=v2")
    @GET("vector_stores/{vector_store_id}/files")
    Single<OpenAiResponse<VectorStoreFile>> listVectorStoreFiles(@Path("vector_store_id") String vectorStoreId, @QueryMap Map<String, Object> filterRequest);

    @Headers("OpenAI-Beta: assistants=v2")
    @GET("vector_stores/{vector_store_id}/files/{file_id}")
    Single<VectorStoreFile> retrieveVectorStoreFile(@Path("vector_store_id") String vectorStoreId, @Path("file_id") String fileId);


    /**
     * Delete a vector store file. This will remove the file from the vector store but the file itself will not be deleted. To delete the file, use the delete file endpoint.
     */
    @Headers("OpenAI-Beta: assistants=v2")
    @DELETE("vector_stores/{vector_store_id}/files/{file_id}")
    Single<DeleteResult> deleteVectorStoreFile(@Path("vector_store_id") String vectorStoreId, @Path("file_id") String fileId);

    /**
     * Vector store file batches represent operations to add multiple files to a vector store.
     */
    @Headers("OpenAI-Beta: assistants=v2")
    @POST("vector_stores/{vector_store_id}/file_batches")
    Single<VectorStoreFilesBatch> createVectorStoreFileBatch(@Path("vector_store_id") String vectorStoreId, @Body VectorStoreFilesBatchRequest request);

    @Headers("OpenAI-Beta: assistants=v2")
    @GET("vector_stores/{vector_store_id}/file_batches/{batch_id}")
    Single<VectorStoreFilesBatch> retrieveVectorStoreFileBatch(@Path("vector_store_id") String vectorStoreId, @Path("batch_id") String batchId);

    /**
     * Cancel a vector store file batch. This attempts to cancel the processing of files in this batch as soon as possible.
     */
    @Headers("OpenAI-Beta: assistants=v2")
    @POST("vector_stores/{vector_store_id}/file_batches/{batch_id}/cancel")
    Single<VectorStoreFilesBatch> cancelVectorStoreFileBatch(@Path("vector_store_id") String vectorStoreId, @Path("batch_id") String batchId);

    @Headers("OpenAI-Beta: assistants=v2")
    @GET("vector_stores/{vector_store_id}/file_batches/{batch_id}/files")
    Single<OpenAiResponse<VectorStoreFile>> listVectorStoreFilesInBatch(@Path("vector_store_id") String vectorStoreId, @Path("batch_id") String batchId, @QueryMap Map<String, Object> filterRequest);

    @POST("batches")
    Single<Batch> createBatch(@Body BatchRequest request);

    @GET("batches/{batch_id}")
    Single<Batch> retrieveBatch(@Path("batch_id") String batchId);

    @POST("batches/{batch_id}/cancel")
    Single<Batch> cancelBatch(@Path("batch_id") String batchId);

    @GET("batches")
    Single<OpenAiResponse<Batch>> listBatches(@QueryMap Map<String, Object> filterRequest);

    // Queue operations
    @POST("queue/register")
    Single<String> registerQueue(@Body Register register);

    @GET("queue/eventbus")
    Single<EventbusConfig> getEventbus();

    @POST("queue/put")
    Single<Object> putTask(@Body Put put);

    @POST("queue/take")
    Single<Map<String, List<Task>>> takeTasks(@Body Take take);

    @POST("queue/{task_id}/cancel")
    Single<String> cancelTask(@Path("task_id") String taskId);

    @POST("queue/{task_id}/complete")
    Single<String> completeTask(@Path("task_id") String taskId, @Body Map<String, Object> data);

    @GET("queue/{task_id}")
    Single<Task> getTask(@Path("task_id") String taskId);

    @GET("queue/{queue}/metadata")
    Single<Queue> getQueue(@Path("queue") String queue);

    @POST("web/search")
    Single<WebSearchResponse> webSearch(@Body WebSearchRequest request);

    @POST("web/crawl")
    Single<WebCrawlResponse> webCrawl(@Body WebCrawlRequest request);

    @POST("web/extract")
    Single<WebExtractResponse> webExtract(@Body WebExtractRequest request);

    // Response API operations
    /**
     * Create a new response (non-streaming mode).
     * POST /v1/responses
     */
    @POST("responses")
    Single<com.theokanning.openai.response.Response> createResponse(@Body com.theokanning.openai.response.CreateResponseRequest request);

    /**
     * Create a new response (streaming mode with SSE).
     * POST /v1/responses
     */
    @Streaming
    @POST("responses")
    Call<ResponseBody> createResponseStream(@Body com.theokanning.openai.response.CreateResponseRequest request);

    /**
     * Retrieve a response by ID.
     * GET /v1/responses/{response_id}
     */
    @GET("responses/{response_id}")
    Single<com.theokanning.openai.response.Response> getResponse(@Path("response_id") String responseId);

    // Space API operations

    @POST("space/create")
    Single<com.theokanning.openai.BellaResponse<String>> createSpace(@Body com.theokanning.openai.space.CreateSpaceRequest request);

    @POST("space/name/update")
    Single<com.theokanning.openai.BellaResponse<Boolean>> updateSpaceName(@Body com.theokanning.openai.space.UpdateSpaceNameRequest request);

    @GET("space/get")
    Single<com.theokanning.openai.BellaResponse<com.theokanning.openai.space.Space>> getSpace(@Query("spaceCode") String spaceCode);

    @GET("space/list")
    Single<com.theokanning.openai.BellaResponse<java.util.List<com.theokanning.openai.space.Space>>> listSpaces(@Query("spaceCodes") java.util.List<String> spaceCodes);

    @POST("space/owner/change")
    Single<com.theokanning.openai.BellaResponse<Boolean>> changeSpaceOwner(@Body com.theokanning.openai.space.ChangeSpaceOwnerRequest request);

    @POST("space/role/create")
    Single<com.theokanning.openai.BellaResponse<Boolean>> createRole(@Body com.theokanning.openai.space.CreateRoleRequest request);

    @GET("space/role/list")
    Single<com.theokanning.openai.BellaResponse<java.util.List<com.theokanning.openai.space.RoleWithSpace>>> listMemberRoles(@Query("memberUid") String memberUid);

    @POST("space/member/create")
    Single<com.theokanning.openai.BellaResponse<Boolean>> createMembers(@Body com.theokanning.openai.space.CreateMemberRequest request);

    @POST("space/member/remove")
    Single<com.theokanning.openai.BellaResponse<Boolean>> removeMember(@Body com.theokanning.openai.space.RemoveMemberRequest request);

    @POST("space/member/update")
    Single<com.theokanning.openai.BellaResponse<Boolean>> updateMemberRole(@Body com.theokanning.openai.space.UpdateMemberRoleRequest request);

    @POST("space/member/exit")
    Single<com.theokanning.openai.BellaResponse<Boolean>> exitSpace(@Body com.theokanning.openai.space.ExitSpaceRequest request);

    @GET("space/member/list")
    Single<com.theokanning.openai.BellaResponse<java.util.List<com.theokanning.openai.space.Member>>> listMembers(@Query("spaceCode") String spaceCode);

    @GET("space/member/role")
    Single<com.theokanning.openai.BellaResponse<com.theokanning.openai.space.RoleWithSpace>> getMemberRole(@Query("memberUid") String memberUid,
                                                                                                           @Query("spaceCode") String spaceCode);
}
