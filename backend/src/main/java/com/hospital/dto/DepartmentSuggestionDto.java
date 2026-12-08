package com.hospital.dto;

import java.util.List;

// emergency true ise bölüm önerilmez, ekranda 112 uyarısı çıkar
public record DepartmentSuggestionDto(boolean emergency, List<Suggestion> suggestions) {

    // matchedWords: hastanın yazısında bu bölüme işaret eden ifadeler ("göğüs ağrısı", "çarpıntı")
    public record Suggestion(Long departmentId, String departmentName, List<String> matchedWords) {
    }
}
