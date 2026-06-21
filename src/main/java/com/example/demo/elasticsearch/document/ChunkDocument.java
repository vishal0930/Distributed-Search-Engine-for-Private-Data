package com.example.demo.elasticsearch.document;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.LocalDateTime;

@org.springframework.data.elasticsearch.annotations.Document(indexName = "chunk_documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChunkDocument {

    @Id
    private String id;

    @Field(type = FieldType.Keyword)
    private String tenantId;

    @Field(type = FieldType.Keyword)
    private String documentId;

    @Field(type = FieldType.Keyword)
    private String originalFilename;

    @Field(type = FieldType.Integer)
    private Integer chunkIndex;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String text;

    @Field(type = FieldType.Integer)
    private Integer pageNumber;

    @Field(type = FieldType.Integer)
    private Integer tokenCount;

    @Field(type = FieldType.Date)
    private LocalDateTime createdAt;
}
