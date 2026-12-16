package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AiEvidenceSourceDto {

    @JsonProperty("source_id")
    private String sourceId;

    @JsonProperty("title")
    private String title;

    @JsonProperty("publisher")
    private String publisher;

    @JsonProperty("url_or_doi")
    private String urlOrDoi;

    @JsonProperty("version_or_year")
    private String versionOrYear;

    public AiEvidenceSourceDto() {
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public String getUrlOrDoi() {
        return urlOrDoi;
    }

    public void setUrlOrDoi(String urlOrDoi) {
        this.urlOrDoi = urlOrDoi;
    }

    public String getVersionOrYear() {
        return versionOrYear;
    }

    public void setVersionOrYear(String versionOrYear) {
        this.versionOrYear = versionOrYear;
    }
}
