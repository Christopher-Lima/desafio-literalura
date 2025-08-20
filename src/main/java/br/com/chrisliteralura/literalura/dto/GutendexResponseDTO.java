package br.com.chrisliteralura.literalura.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GutendexResponseDTO {
    private Integer count;
    private List<GutendexBookDTO> results;

    public Integer getCount() { return count; }
    public List<GutendexBookDTO> getResults() { return results; }
}
