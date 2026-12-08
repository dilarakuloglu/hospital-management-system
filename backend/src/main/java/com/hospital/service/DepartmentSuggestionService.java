package com.hospital.service;

import com.hospital.dto.DepartmentSuggestionDto;
import com.hospital.entity.enums.Gender;
import com.hospital.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Şikâyet metnindeki anahtar kelimelere bakıp bölüm önerir. Yapay zekâ yok, kurallar aşağıda.
// Kelimeler Türkçe karaktersiz yazılır ("gogus"); hastanın yazısı da aynı biçime çevrilip karşılaştırılır.
// "*" kelimenin sonuna gelebilecek ekler demek: "agri*" → ağrı, ağrısı, ağrıyor
@Service
public class DepartmentSuggestionService {

    private static final Locale TR = Locale.forLanguageTag("tr");

    // Bunlardan biri geçerse bölüm önerilmez, hasta 112'ye yönlendirilir
    private static final List<String> EMERGENCY = List.of(
            "nefes alamiyorum", "nefes alamiyor*", "bogul*",
            "gogs* baski*", "gogus* baski*", "siddetli gogus*", "gogsum sikis*",
            "bayild*", "bayiliyor*", "bilinc*", "kendimi kaybed*",
            "felc*", "yuzum kay*", "agzim kay*", "konusamiyor*",
            "kan kus*", "zehirlen*", "intihar*", "kendime zarar*", "nobet geciriyor*");

    // Bölüm adı → o bölüme işaret eden ifadeler
    private static final Map<String, List<String>> KEYWORDS = Map.of(
            "Kardiyoloji", List.of(
                    "gogus* agri*", "gogs* agri*", "carpinti*", "kalp*", "kalbim*", "tansiyon*", "nabz*", "nabiz*",
                    "ritim*", "merdiven cik*", "efor*", "ayak* sis*", "bacak* sis*"),
            "Dahiliye", List.of(
                    "ates*", "halsiz*", "yorgun*", "seker*", "diyabet*", "mide*", "karin*", "karnim*", "ishal*",
                    "kabiz*", "bulanti*", "kusma*", "kusuyor*", "istah*", "kilo*", "tiroid*", "guatr*",
                    "kansiz*", "demir eksik*", "kolesterol*", "hazimsiz*", "reflu*", "gaz", "gazim*", "oksur*", "balgam*",
                    "grip*", "nefes darli*", "idrar*"),
            "Dermatoloji", List.of(
                    "cilt*", "cildim*", "deri", "derim*", "deride*", "kasinti*", "kasiniyor*", "dokuntu*", "sivilce*", "akne*", "egzama*",
                    "sedef*", "leke*", "sac dokul*", "sacim dokul*", "saclarim dokul*", "kepek*", "tirnak*",
                    "mantar*", "sigil*", "kurdesen*", "kizarik*", "yara", "yaram*", "yaralar*", "benlerim*"),
            "Göz Hastalıkları", List.of(
                    "goz*", "gozum*", "gozlerim*", "gorme*", "goremiyor*", "bulanik gor*", "cift gor*", "gozluk*",
                    "sulanma*", "capak*", "batma*", "isiga hassas*", "uzagi*", "yakini*", "katarakt*"),
            "Kadın Hastalıkları ve Doğum", List.of(
                    "adet*", "regl*", "gebe*", "hamile*", "dogum*", "yumurtalik*", "rahim*", "akinti*", "vajina*",
                    "menopoz*", "smear*", "kasik agri*", "kasigim*", "meme*", "kisirlik*", "cocuk istiyor*"),
            "Kulak Burun Boğaz", List.of(
                    "kulak*", "kulagim*", "isitme*", "duyamiyor*", "cinlama*", "cinliyor*", "bogaz*", "bogazim*",
                    "burun*", "burnum*", "geniz*", "sinuzit*", "horla*", "bademcik*", "ses* kisik*", "sesim kis*",
                    "yutkun*", "koku alamiyor*", "bas donme*", "basim donuyor*"),
            "Nöroloji", List.of(
                    "bas agri*", "basim agri*", "basim cok agri*", "migren*", "uyusma*", "uyusuyor*",
                    "karincalan*", "titreme*", "titriyor*", "unutkan*", "hafiza*", "bas donme*", "basim donuyor*",
                    "denge*", "sinir*", "havale*", "epilepsi*"),
            "Ortopedi", List.of(
                    "diz*", "bel", "belim*", "bel agri*", "bel fitig*", "boyun*", "boynum*", "omuz*", "omzum*",
                    "kirik*", "kirildi*", "burkul*", "eklem*", "kemik*", "sirt*", "sirtim*", "topug*", "topuk*",
                    "bilek*", "bilegim*", "kalca*", "menisk*", "fitik*", "kas agri*", "spor sakat*"));

    private final DepartmentRepository departmentRepository;

    public DepartmentSuggestionService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // gender: hastanın cinsiyeti. Hastaya randevu veremeyecek bölüm (erkeğe Kadın Doğum) önerilmez. null: süzme yok
    @Transactional(readOnly = true)
    public DepartmentSuggestionDto suggest(String text, Gender gender) {
        String lower = text.toLowerCase(TR);
        String folded = fold(lower);

        if (!findMatches(EMERGENCY, lower, folded).isEmpty()) {
            return new DepartmentSuggestionDto(true, List.of());
        }

        // Her bölüm için eşleşen ifadeler; puan = eşleşen kelime sayısı (çok kelimeli ifade daha belirgin)
        List<Scored> scored = new ArrayList<>();
        KEYWORDS.forEach((name, keywords) -> {
            Set<String> matches = findMatches(keywords, lower, folded);
            if (!matches.isEmpty()) {
                int score = matches.stream().mapToInt(m -> m.split(" +").length).sum();
                departmentRepository.findByName(name)
                        .filter(d -> gender == null || d.accepts(gender))
                        .ifPresent(d -> scored.add(new Scored(
                                new DepartmentSuggestionDto.Suggestion(d.getId(), d.getName(), List.copyOf(matches)), score)));
            }
        });

        // En yüksek puanlı bölüm; ikinci bölüm puanı birincinin en az yarısıysa o da gösterilir
        // Puan eşitse alfabetik, böylece aynı metin hep aynı sonucu verir
        scored.sort(Comparator.comparingInt(Scored::score).reversed()
                .thenComparing(s -> s.suggestion().departmentName()));
        List<DepartmentSuggestionDto.Suggestion> result = new ArrayList<>();
        for (Scored s : scored) {
            if (result.size() == 2 || (!result.isEmpty() && s.score() * 2 < scored.get(0).score())) {
                break;
            }
            result.add(s.suggestion());
        }
        return new DepartmentSuggestionDto(false, result);
    }

    // Eşleşen yerleri hastanın kendi yazdığı haliyle döner ("göğüs ağrısı")
    private static Set<String> findMatches(List<String> keywords, String lower, String folded) {
        Set<String> found = new LinkedHashSet<>();
        for (String keyword : keywords) {
            Matcher m = toPattern(keyword).matcher(folded);
            while (m.find()) {
                found.add(lower.substring(m.start(), m.end()));
            }
        }
        return found;
    }

    // "gogus* agri*" → kelime başında başlayan, sonuna ek alabilen bir regex
    private static Pattern toPattern(String keyword) {
        String regex = keyword.replace("*", "[a-z]*").replace(" ", " +");
        return Pattern.compile("(?<![a-z])" + regex + "(?![a-z])");
    }

    // Türkçe harfleri sadeleştirir, harf olmayan her şeyi boşluk yapar. Uzunluk değişmez,
    // böylece bulunan yerin başı ve sonu, hastanın yazdığı metinde de aynı yerdir
    static String fold(String lower) {
        StringBuilder sb = new StringBuilder(lower.length());
        for (char c : lower.toCharArray()) {
            sb.append(switch (c) {
                case 'ç' -> 'c';
                case 'ğ' -> 'g';
                case 'ı' -> 'i';
                case 'ö' -> 'o';
                case 'ş' -> 's';
                case 'ü' -> 'u';
                case 'â' -> 'a';
                case 'î' -> 'i';
                case 'û' -> 'u';
                default -> (c >= 'a' && c <= 'z') ? c : ' ';
            });
        }
        return sb.toString();
    }

    private record Scored(DepartmentSuggestionDto.Suggestion suggestion, int score) {
    }
}
