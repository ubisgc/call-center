package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Paginated list of incidents")
public record IncidentPageDto(
        @Schema(description = "Incidents on this page") List<IncidentDto> content,
        @Schema(description = "Current page number (0-based)") int page,
        @Schema(description = "Page size") int size,
        @Schema(description = "Total number of incidents matching the filter") long totalElements,
        @Schema(description = "Total number of pages") int totalPages
) {}
