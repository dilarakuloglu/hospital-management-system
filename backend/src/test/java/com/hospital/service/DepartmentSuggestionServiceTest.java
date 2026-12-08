package com.hospital.service;

import com.hospital.dto.DepartmentSuggestionDto;
import com.hospital.entity.Department;
import com.hospital.entity.enums.Gender;
import com.hospital.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Veritabanı yok: repository sahte (mock), bölüm adını verince aynı adlı bir bölüm döner
class DepartmentSuggestionServiceTest {

    private DepartmentSuggestionService service;

    @BeforeEach
    void setUp() {
        DepartmentRepository repository = mock(DepartmentRepository.class);
        when(repository.findByName(anyString())).thenAnswer(inv -> {
            Department d = new Department();
            d.setName(inv.getArgument(0));
            if (d.getName().startsWith("Kadın")) {
                d.setOnlyGender(Gender.FEMALE); // gerçek veritabanındaki gibi
            }
            return Optional.of(d);
        });
        service = new DepartmentSuggestionService(repository);
    }

    private List<String> names(String text) {
        return service.suggest(text, null).suggestions().stream()
                .map(DepartmentSuggestionDto.Suggestion::departmentName)
                .toList();
    }

    @Test
    void chestPainGoesToCardiology() {
        assertThat(names("Merdiven çıkınca göğüs ağrısı ve çarpıntı oluyor")).first().isEqualTo("Kardiyoloji");
    }

    @Test
    void worksWithoutTurkishCharacters() {
        assertThat(names("dizim cok agriyor, merdivende zorlaniyorum")).containsExactly("Ortopedi");
    }

    @Test
    void returnsWordsAsPatientWroteThem() {
        DepartmentSuggestionDto result = service.suggest("Kulağım çınlıyor", null);
        assertThat(result.suggestions().get(0).matchedWords()).containsExactly("kulağım", "çınlıyor");
    }

    @Test
    void dizzinessSuggestsTwoDepartments() {
        assertThat(names("Başım dönüyor")).containsExactly("Kulak Burun Boğaz", "Nöroloji");
    }

    @Test
    void emergencyWordsSuggestNothing() {
        DepartmentSuggestionDto result = service.suggest("Göğsümde baskı var, nefes alamıyorum", null);
        assertThat(result.emergency()).isTrue();
        assertThat(result.suggestions()).isEmpty();
    }

    @Test
    void wordInsideAnotherWordDoesNotMatch() {
        // "bel" kelimesi "belki" içinde geçiyor ama Ortopedi önerilmemeli
        assertThat(names("belki bir şey yoktur")).isEmpty();
    }

    @Test
    void womensHealthIsNotSuggestedToMen() {
        String text = "Kasık ağrım var";
        assertThat(service.suggest(text, Gender.FEMALE).suggestions()).isNotEmpty();
        assertThat(service.suggest(text, Gender.MALE).suggestions()).isEmpty();
    }
}
