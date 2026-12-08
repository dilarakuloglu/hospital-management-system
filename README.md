# Defne Poliklinik: Hastane Poliklinik Randevu Sistemi

Hastaların online randevu aldığı, hekimlerin muayene kaydı girdiği, yöneticinin hekim, izin ve resmî tatilleri
yönettiği bir poliklinik randevu sistemi. "Defne Poliklinik" uydurma bir marka adıdır.

- **Backend:** Spring Boot 3.5 (Java 21), Spring Security, Spring Data JPA, MySQL
- **Sunucu tarafı sayfalar:** Thymeleaf (ana sayfa, hekim sayfaları, giriş, kayıt, yönetim paneli)
- **Hasta ve hekim ekranları:** React 19 + Vite
- **Harici API:** [Nager.Date](https://date.nager.at): Türkiye resmî tatilleri
- **Yayın:** AWS EC2 (uygulama) + RDS MySQL (veritabanı)

Canlı demo: http://16.171.21.106

## İçindekiler

- [Özellikler](#özellikler)
- [Mimari](#mimari)
- [Kurulum ve çalıştırma](#kurulum-ve-çalıştırma)
- [Örnek hesaplar](#örnek-hesaplar)
- [Testler](#testler)
- [Tek jar olarak paketleme ve AWS'e yükleme](#tek-jar-olarak-paketleme-ve-awse-yükleme)
- [REST API](#rest-api)
- [Klasör yapısı](#klasör-yapısı)

## Özellikler

### Ziyaretçi (giriş yapmadan)

- Ana sayfa: bölümler, hekimler, fotoğraflar, iletişim ve harita.
- **Çalışma saatleri:** "Şu an açık / kapalı" durumu ve bu haftanın günleri. Resmî tatil olan gün "Kapalı" görünür.
- Hekim sayfası: özgeçmiş (eğitim, deneyim, yayınlar, diller).
- Kayıt ol (ad soyad, T.C. kimlik no, doğum tarihi, cinsiyet, telefon, e-posta) ve giriş yap.

### Hasta

- **Randevu al**, üç adım:
  1. Hekim ve saat: bölüm ve hekim seçilir, haftalık takvimden boş saate tıklanır. Hekim kartından özgeçmiş açılır.
  2. Şikâyet: isteğe bağlı kısa açıklama.
  3. Önizleme ve onay.
- **Şikâyete göre bölüm önerisi:** hasta şikâyetini yazar, sistem uygun bölümü gerekçesiyle önerir. Kurallar
  anahtar kelimelere dayanır, yapay zekâ kullanılmaz. Acil belirtilerde ("nefes alamıyorum" gibi) bölüm önerilmez,
  112 uyarısı çıkar.
- **Randevularım:** yaklaşan ve geçmiş randevular. Randevuya 24 saatten fazla varsa onay kutusuyla iptal edilebilir.
  Hekimin girdiği muayene sonucu (tanı, bulgular, tedavi) geçmiş randevunun kartında okunur.
- **Profilim:** iletişim bilgilerini güncelleme, şifre değiştirme.

### Hekim

- Seçilen günün hasta listesi ve hasta bilgileri (yaş, cinsiyet, kan grubu, şikâyet).
- Muayene kaydı girme ve düzenleme. Kaydı girilen randevu "Tamamlandı" olur.
- Gelmeyen hastayı "Gelmedi" olarak işaretleme.

### Yönetici

- **Genel bakış:** bugünün randevuları ve sıradaki resmî tatil.
- **Hekimler:** ekleme, bilgi ve haftalık çalışma takvimi düzenleme, pasifleştirme. Takvim değişikliği mevcut
  randevularla çakışırsa önce uyarı ve onay istenir; onaylanırsa çakışan randevular iptal edilir.
- **Hastalar:** ad soyad, T.C. no veya e-posta ile arama; hastanın randevu geçmişi. Hasta kimlik bilgilerini
  (ad soyad, T.C. no, doğum tarihi, cinsiyet) kendisi değiştiremez; kayıtta hata varsa yönetici buradan düzeltir.
- **İzinler:** hekime tarih aralığı olarak izin ekleme ve silme. O günlerde randevu varsa yine onay istenir.
- **Tatiller:** Nager.Date'ten çekilen resmî tatiller ve "Nager.Date'ten güncelle" butonu.

### Randevu kuralları

- Boş saatler hekimin haftalık takviminden, randevu süresine göre üretilir (15, 20 veya 30 dakika).
- Geçmiş saatler, hafta sonu, resmî tatiller ve hekimin izinli olduğu günler kapalıdır.
- Aynı saate ikinci randevu alınamaz. Bu kural randevu kaydedilirken sunucuda yeniden kontrol edilir; ekran eski
  kalmış olsa bile geçersiz randevu oluşmaz.
- En fazla 30 gün ilerisine randevu alınabilir.
- Hasta aynı anda iki yerde olamaz: başka hekimdeki randevusuyla çakışan saatler takvimde kapalı görünür ve
  sunucu bu saatlere randevu kaydetmez. Randevu süreleri farklı olduğu için başlangıç saatine değil, saat aralığına bakılır.
- Randevuya 24 saatten az kaldıysa hasta iptal edemez.
- Kadın Hastalıkları ve Doğum yalnızca kadın hastalara hizmet verir. Erkek hasta bölümü görür ama randevu
  alamaz; bölüm önerisinde de çıkmaz.

## Mimari

```
Tarayıcı
  ├─ Thymeleaf sayfaları (/, /hekimler/{id}, /login, /register, /admin/**)
  └─ React uygulaması (/randevu/)  ──fetch──>  REST API (/api/**)
                                                   │
                      Controller → Service → Repository → MySQL
                                       │
                                       └─> NagerDateClient → date.nager.at (resmî tatiller)
```

- **Katmanlı yapı:** `controller` (HTTP), `service` (iş kuralları), `repository` (Spring Data JPA), `entity`
  (tablolar), `dto` (dışarıya giden ve dışarıdan gelen veri).
- **Güvenlik:** form ile giriş, oturum (session) ve BCrypt ile şifrelenmiş parolalar. Rol bazlı yetki:
  - `PATIENT`: `/api/appointments/**`, `/api/profile/**`
  - `DOCTOR`: `/api/doctor/**`
  - `ADMIN`: `/admin/**`

  CSRF koruması açıktır. React, token'ı `XSRF-TOKEN` çerezinden okuyup `X-XSRF-TOKEN` başlığıyla gönderir.
- **Hatalar:** API hataları `ApiExceptionHandler` ile tek biçimde döner (`status`, `message`, alan hataları).
- **Saat dilimi:** uygulama ve veritabanı bağlantısı `Europe/Istanbul` kullanır.
- **Veritabanı:** 12 tablo:
  - `users`, `patients`, `doctors`, `departments`
  - `doctor_schedules`, `doctor_leaves`
  - `doctor_educations`, `doctor_experiences`, `doctor_publications`
  - `appointments`, `medical_records`, `holidays`

  Tablolar entity sınıflarından otomatik oluşturulur (`ddl-auto=update`).

## Kurulum ve çalıştırma

### Gerekenler

- Java 21 veya üstü
- Node.js 20.19 veya üstü
- MySQL 8

### 1. Veritabanı şifresi

Veritabanı (`hospital_db`) ilk çalıştırmada kendiliğinden oluşturulur. Sadece MySQL kullanıcı adı ve şifresi gerekir:

```bash
cp backend/src/main/resources/application-secret.properties.example backend/src/main/resources/application-secret.properties
```

Bu dosyaya kendi MySQL kullanıcı adınızı ve şifrenizi yazın. Dosya `.gitignore`'da olduğu için GitHub'a gönderilmez.

### 2. Backend (port 8080)

```bash
cd backend
./mvnw spring-boot:run
```

İlk çalıştırmada örnek veriler eklenir: 8 bölüm, 16 hekim ve özgeçmişleri, 8 hasta, örnek randevular ve muayene
kayıtları. Resmî tatiller Nager.Date'ten çekilip veritabanına kaydedilir.

### 3. Frontend (port 5173)

Ayrı bir terminalde:

```bash
cd frontend
npm install
npm run dev
```

Vite, `/api` isteklerini 8080'deki backend'e yönlendirir.

### 4. Kullanım

http://localhost:8080 adresini açın ve aşağıdaki hesaplardan biriyle giriş yapın:
- Hasta ve hekim, giriş yapınca React ekranlarına (http://localhost:5173) yönlendirilir.
- Yönetici, giriş yapınca yönetim paneline (`/admin`) yönlendirilir.

## Örnek hesaplar

Hasta örnek hesaplarının şifresi: `Test1234!`. Hekim ve yönetici hesapları burada paylaşılmaz.

| Rol | E-posta | Ad |
|---|---|---|
| Hasta | `hasta1@hastane.test` | Deniz Arslan |
| Hasta | `hasta2@hastane.test` … `hasta8@hastane.test` | |

Denemek için: `hasta1` ile girin, Randevularım'da 1 Aralık / Mehmet Kaya kartındaki **Muayene sonucu**'nu açın.
Hekimin girdiği tanı, bulgular ve tedavi burada görünür.

## Testler

```bash
cd backend
./mvnw test
```

- `DepartmentSuggestionServiceTest`: şikâyete göre bölüm önerisi. Türkçe karaktersiz yazım, acil durum, kelime
  içinde eşleşmeme gibi durumları dener. Veritabanı gerekmez.
- `BackendApplicationTests`: uygulamanın ayağa kalktığını kontrol eder. MySQL'in çalışıyor olması gerekir.

Frontend için lint:

```bash
cd frontend
npm run lint
```

## Tek jar olarak paketleme ve AWS'e yükleme

React uygulaması Spring Boot'un içine gömülür; sonuç tek bir jar dosyasıdır ve React `/randevu/` adresinden sunulur.

```bash
cd frontend
npm run build
```

```bash
cd backend
./mvnw -DskipTests package
```

Ortaya çıkan dosya: `backend/target/backend-0.0.1-SNAPSHOT.jar`. `npm run build`, React'i
`backend/src/main/resources/static/randevu/` klasörüne yazar; bu klasör git'e eklenmez.

Sunucuda `prod` profili kullanılır (`application-prod.properties`):
- uygulama 80 numaralı portta çalışır,
- React adresi `/randevu/` olur,
- veritabanı bilgileri ortam değişkenlerinden okunur (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

`deploy/` klasöründe:

| Dosya | Ne işe yarar |
|---|---|
| `defne.service` | Uygulamayı EC2'de servis olarak çalıştıran systemd dosyası. Sunucu açılınca başlar, çökerse yeniden başlar. |
| `defne.env.example` | Sunucudaki `/etc/defne.env` için şablon. Asıl dosya sadece sunucuda durur (`chmod 600`). |
| `fill-weekdays.sql` | Örnek hekimlerin hepsini hafta içi her gün çalışır yapan, bir kerelik veritabanı güncellemesi. |

Yeni sürümü yüklemek (`<anahtar>.pem` EC2 anahtar dosyanız):

```bash
scp -i <anahtar>.pem backend/target/backend-0.0.1-SNAPSHOT.jar ec2-user@<EC2-IP>:app.jar
```

```bash
ssh -i <anahtar>.pem ec2-user@<EC2-IP> 'sudo systemctl restart defne'
```

## REST API

Tüm uç noktalar giriş gerektirir. Veri değiştiren isteklerde CSRF başlığı (`X-XSRF-TOKEN`) gerekir.

| Yöntem | Adres | Kim | Açıklama |
|---|---|---|---|
| GET | `/api/me` | herkes | Giriş yapan kullanıcı ve rolü |
| PUT | `/api/me/password` | herkes | Şifre değiştirme |
| GET | `/api/departments` | herkes | Bölümler |
| GET | `/api/departments/{id}/doctors` | herkes | Bölümün aktif hekimleri |
| POST | `/api/departments/suggest` | herkes | Şikâyet metnine göre bölüm önerisi |
| GET | `/api/doctors/{id}/profile` | herkes | Hekim özgeçmişi |
| GET | `/api/doctors/{id}/availability?from=&to=` | herkes | Günlere göre boş ve dolu saatler |
| GET | `/api/holidays` | herkes | Resmî tatiller |
| GET, POST | `/api/appointments` | hasta | Randevularım; yeni randevu |
| PATCH | `/api/appointments/{id}/cancel` | hasta | Randevu iptali |
| GET | `/api/appointments/{id}/record` | hasta | Kendi muayene sonucu |
| GET, PUT | `/api/profile` | hasta | Profil bilgileri |
| GET | `/api/doctor/appointments` | hekim | Hekimin randevuları |
| GET, PUT | `/api/doctor/appointments/{id}/record` | hekim | Muayene kaydı |
| PATCH | `/api/doctor/appointments/{id}/no-show` | hekim | "Gelmedi" işareti |

## Klasör yapısı

```
backend/
  src/main/java/com/hospital/
    client/        Nager.Date istemcisi
    config/        güvenlik, web ayarları, örnek veriler
    controller/
      api/         React'in kullandığı REST uç noktaları
      web/         Thymeleaf sayfaları ve yönetim paneli
    dto/           istek ve cevap nesneleri
    entity/        veritabanı tabloları
    exception/     hata sınıfları ve ortak hata cevabı
    repository/    Spring Data JPA arayüzleri
    security/      giriş, kullanıcı bilgisi, rol yönlendirme
    service/       iş kuralları
  src/main/resources/
    templates/     Thymeleaf sayfaları
    static/        CSS, resimler
frontend/
  src/
    pages/         Randevu al, Randevularım, Profilim, hekimin günü
    components/    hekim takvimi, özgeçmiş paneli, onay kutusu, bölüm önerisi
    api.js         backend'e giden tüm istekler
deploy/            AWS sunucu dosyaları
```
