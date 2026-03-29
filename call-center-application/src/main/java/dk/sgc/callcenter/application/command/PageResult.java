package dk.sgc.callcenter.application.command;

import java.util.List;

public record PageResult<T>(List<T> content, int page, int size, long totalElements) {}
