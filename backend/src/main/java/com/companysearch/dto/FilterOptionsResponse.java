package com.companysearch.dto;

import java.util.List;

public record FilterOptionsResponse(List<String> states, List<String> statuses) { }
