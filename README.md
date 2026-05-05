# Bai 4 - Noi dau "Mat khau khong khop" (Cross-field Validation)

## Phan 1 - Phan tich va de xuat da giai phap

### Input

Form dang ky gui len DTO gom 3 truong:

- `username`: ten dang nhap.
- `password`: mat khau nguoi dung nhap.
- `confirmPassword`: mat khau xac nhan.

Du lieu can chu y:

- `password = "abc123"` va `confirmPassword = "abc123"`: hop le.
- `password = "abc123"` va `confirmPassword = "abc124"`: khong hop le.
- `password = null` va `confirmPassword = null`: khong duoc lam server bi `NullPointerException`.

### Output

- Hop le: request duoc xu ly tiep, he thong chuyen sang trang thanh cong.
- Khong hop le: Bean Validation tra loi ve form, hien thi loi tai truong `confirmPassword`.

### Giai phap 1 - Xu ly thu cong trong Controller hoac Service

Controller nhan DTO, sau do dung `if-else` de so sanh:

```java
if (!Objects.equals(registerRequest.getPassword(), registerRequest.getConfirmPassword())) {
    bindingResult.rejectValue("confirmPassword", "password.mismatch", "Mat khau xac nhan khong khop");
}
```

Uu diem:

- De hieu voi bai toan nho.
- Khong can tao annotation va validator rieng.

Nhuoc diem:

- Controller bi tron logic nghiep vu validation.
- Moi form co cap mat khau lai phai viet lai `if-else`.
- De quen xu ly null-safe neu dung `password.equals(confirmPassword)`.

### Giai phap 2 - Custom Validation cap do Class

Viet annotation `@PasswordMatches` gan tren dau class DTO:

```java
@PasswordMatches(
        passwordField = "password",
        confirmPasswordField = "confirmPassword",
        message = "Mat khau xac nhan khong khop"
)
public class RegisterRequest {
    // username, password, confirmPassword
}
```

Validator nhan vao ca object DTO, doc 2 property `password` va `confirmPassword`, sau do so sanh bang:

```java
Objects.equals(password, confirmPassword)
```

`Objects.equals` khong gay `NullPointerException`: neu ca 2 gia tri deu `null` thi ket qua la `true`; viec bat buoc khong duoc rong/null giao cho `@NotBlank` tren tung field.

## Phan 2 - So sanh va lua chon

| Tieu chi | Xu ly thu cong trong Controller/Service | Custom Validation Class-Level |
| --- | --- | --- |
| Boilerplate code | It file hon luc ban dau, nhung `if-else` lap lai o nhieu noi | Can tao annotation va validator, nhung DTO dung rat gon |
| Tai su dung cho form doi mat khau | Kem, moi form phai viet lai logic so sanh | Tot, chi can gan `@PasswordMatches` va truyen ten field |
| Separation of Concerns | Kem, Controller/Service phai biet chi tiet validation | Tot, validation nam dung tang Bean Validation |
| Xu ly NullPointerException | Phu thuoc lap trinh vien co nho dung null-safe hay khong | Tap trung trong validator, dung `Objects.equals` |
| Kha nang mo rong | Kho bao tri khi nhieu form co cross-field validation | De mo rong cho cac DTO khac co cap field can so sanh |

Lua chon tot nhat: **Giai phap 2 - Custom Validation cap do Class**.

Ly do: Bai toan can so sanh 2 field trong cung object, nen field-level validation khong phu hop. Class-level annotation giup Controller sach hon, logic validation tai su dung duoc, va tranh bay `NullPointerException` mot cach nhat quan.

## Phan 3 - Thiet ke va trien khai

Source code da trien khai theo giai phap 2:

- DTO: `src/main/java/com/re/bt4/dto/RegisterRequest.java`
- Annotation: `src/main/java/com/re/bt4/validation/PasswordMatches.java`
- Validator: `src/main/java/com/re/bt4/validation/PasswordMatchesValidator.java`
- Controller: `src/main/java/com/re/bt4/controller/RegisterController.java`
- Config Spring MVC + Thymeleaf + Validator: `src/main/java/com/re/bt4/config/AppConfig.java`
- Form: `src/main/resources/templates/register-form.html`

Trong `PasswordMatchesValidator`, object DTO duoc truyen vao ham:

```java
public boolean isValid(Object value, ConstraintValidatorContext context)
```

Validator doc 2 truong theo ten property:

```java
Object password = readProperty(value, passwordField);
Object confirmPassword = readProperty(value, confirmPasswordField);
```

Ham `readProperty` dung JavaBeans `Introspector` de tim getter tuong ung, vi du:

- `password` -> `getPassword()`
- `confirmPassword` -> `getConfirmPassword()`

Neu 2 gia tri khong khop, loi duoc gan ve field `confirmPassword`:

```java
context.buildConstraintViolationWithTemplate(message)
        .addPropertyNode(confirmPasswordField)
        .addConstraintViolation();
```

Chay build:

```bash
./gradlew.bat build
```

Deploy file WAR len Tomcat/Jakarta Servlet container, sau do mo:

```text
http://localhost:8080/bt4/register
```
